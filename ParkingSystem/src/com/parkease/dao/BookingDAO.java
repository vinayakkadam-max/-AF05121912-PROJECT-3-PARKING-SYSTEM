package com.parkease.dao;

import com.parkease.model.Booking;
import com.parkease.util.DBConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * BookingDAO — Core JDBC booking operations.
 *
 * Key JDBC concepts demonstrated:
 *  - Transactions (BEGIN / COMMIT / ROLLBACK)
 *  - SELECT ... FOR UPDATE (row-level lock to prevent double booking)
 *  - PreparedStatement with parameters
 *  - ResultSet mapping with JOINs
 */
public class BookingDAO {

    private final ParkingSlotDAO slotDAO = new ParkingSlotDAO();

    // ------------------------------------------------------------------ BOOK SLOT (with transaction)
    /**
     * Books a parking slot atomically using JDBC transactions.
     *
     * Steps:
     *  1. Open connection, disable auto-commit
     *  2. SELECT the slot FOR UPDATE (locks the row)
     *  3. Verify slot is still available
     *  4. INSERT into bookings
     *  5. UPDATE slot status to 'booked'
     *  6. COMMIT — both changes land together
     *  7. ROLLBACK on any exception
     *
     * @return generated booking_id, or -1 on failure.
     */
    public int bookSlot(Booking booking, double ratePerHour) {
        String lockSQL   = "SELECT status FROM parking_slots WHERE slot_id = ? FOR UPDATE";
        String insertSQL = "INSERT INTO bookings (user_id, slot_id, vehicle_no, start_time, end_time, amount, status) VALUES (?, ?, ?, ?, ?, ?, 'active')";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);  // <-- START TRANSACTION
            conn.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);

            // Step 1: Lock the slot row
            PreparedStatement lockPs = conn.prepareStatement(lockSQL);
            lockPs.setString(1, booking.getSlotId());
            ResultSet lockRs = lockPs.executeQuery();

            if (!lockRs.next()) {
                System.out.println("  [!] Slot not found: " + booking.getSlotId());
                conn.rollback();
                return -1;
            }

            // Step 2: Check availability (inside the lock — thread-safe)
            if (!"available".equals(lockRs.getString("status"))) {
                System.out.println("  [!] Slot " + booking.getSlotId() + " was just taken by another user.");
                conn.rollback();
                return -1;
            }

            // Step 3: Calculate amount
            long hrs = booking.getDurationHours();
            double amount = hrs * ratePerHour;
            booking.setAmount(amount);

            // Step 4: Insert booking record
            PreparedStatement ps = conn.prepareStatement(insertSQL, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, booking.getUserId());
            ps.setString(2, booking.getSlotId());
            ps.setString(3, booking.getVehicleNo());
            ps.setTimestamp(4, Timestamp.valueOf(booking.getStartTime()));
            ps.setTimestamp(5, Timestamp.valueOf(booking.getEndTime()));
            ps.setDouble(6, amount);
            ps.executeUpdate();

            // Step 5: Update slot status
            slotDAO.updateStatus(booking.getSlotId(), "booked", conn);

            // Step 6: Get generated booking ID
            ResultSet keys = ps.getGeneratedKeys();
            int bookingId = -1;
            if (keys.next()) bookingId = keys.getInt(1);

            conn.commit();  // <-- COMMIT TRANSACTION
            System.out.println("  [✓] Booking confirmed! ID: #" + bookingId + " | Amount: ₹" + amount);
            return bookingId;

        } catch (SQLException e) {
            System.out.println("  [!] Booking failed. Rolling back transaction...");
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace();
        } finally {
            DBConnection.close(conn);
        }
        return -1;
    }

    // ------------------------------------------------------------------ CANCEL BOOKING
    /**
     * Cancels an active booking and frees the slot. Also uses a transaction.
     */
    public boolean cancelBooking(int bookingId, int userId) {
        String checkSQL  = "SELECT slot_id FROM bookings WHERE booking_id = ? AND user_id = ? AND status = 'active'";
        String cancelSQL = "UPDATE bookings SET status = 'cancelled' WHERE booking_id = ?";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // Verify ownership
            PreparedStatement checkPs = conn.prepareStatement(checkSQL);
            checkPs.setInt(1, bookingId);
            checkPs.setInt(2, userId);
            ResultSet rs = checkPs.executeQuery();

            if (!rs.next()) {
                System.out.println("  [!] Booking not found or already cancelled.");
                conn.rollback();
                return false;
            }

            String slotId = rs.getString("slot_id");

            // Cancel the booking
            PreparedStatement cancelPs = conn.prepareStatement(cancelSQL);
            cancelPs.setInt(1, bookingId);
            cancelPs.executeUpdate();

            // Free the slot
            slotDAO.updateStatus(slotId, "available", conn);

            conn.commit();
            System.out.println("  [✓] Booking #" + bookingId + " cancelled. Slot " + slotId + " is now available.");
            return true;

        } catch (SQLException e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace();
        } finally {
            DBConnection.close(conn);
        }
        return false;
    }

    // ------------------------------------------------------------------ MY BOOKINGS
    public List<Booking> getBookingsByUser(int userId) {
        List<Booking> list = new ArrayList<>();
        String sql = """
                SELECT b.*, ps.type AS slot_type
                FROM bookings b
                JOIN parking_slots ps ON b.slot_id = ps.slot_id
                WHERE b.user_id = ?
                ORDER BY b.booked_at DESC
                """;
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.close(conn);
        }
        return list;
    }

    // ------------------------------------------------------------------ ALL BOOKINGS (Admin)
    public List<Booking> getAllBookings() {
        List<Booking> list = new ArrayList<>();
        String sql = """
                SELECT b.*, u.full_name AS user_full_name, ps.type AS slot_type
                FROM bookings b
                JOIN users u ON b.user_id = u.user_id
                JOIN parking_slots ps ON b.slot_id = ps.slot_id
                ORDER BY b.booked_at DESC
                """;
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                Booking b = mapRow(rs);
                b.setUserFullName(rs.getString("user_full_name"));
                list.add(b);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.close(conn);
        }
        return list;
    }

    // ------------------------------------------------------------------ COMPLETE BOOKING
    public boolean completeBooking(int bookingId) {
        String sql = "UPDATE bookings SET status = 'completed' WHERE booking_id = ? AND status = 'active'";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, bookingId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.close(conn);
        }
        return false;
    }

    // ------------------------------------------------------------------ ROW MAPPER
    private Booking mapRow(ResultSet rs) throws SQLException {
        Booking b = new Booking();
        b.setBookingId(rs.getInt("booking_id"));
        b.setUserId(rs.getInt("user_id"));
        b.setSlotId(rs.getString("slot_id"));
        b.setVehicleNo(rs.getString("vehicle_no"));
        b.setStartTime(rs.getTimestamp("start_time").toLocalDateTime());
        b.setEndTime(rs.getTimestamp("end_time").toLocalDateTime());
        b.setAmount(rs.getDouble("amount"));
        b.setStatus(rs.getString("status"));
        b.setBookedAt(rs.getTimestamp("booked_at").toLocalDateTime());
        try { b.setSlotType(rs.getString("slot_type")); } catch (SQLException ignored) {}
        return b;
    }
}

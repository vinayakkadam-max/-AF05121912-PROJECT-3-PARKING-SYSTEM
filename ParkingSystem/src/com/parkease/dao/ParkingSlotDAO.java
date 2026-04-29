package com.parkease.dao;

import com.parkease.model.ParkingSlot;
import com.parkease.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ParkingSlotDAO — JDBC operations for the parking_slots table.
 */
public class ParkingSlotDAO {

    // ------------------------------------------------------------------ ALL SLOTS
    public List<ParkingSlot> getAllSlots() {
        List<ParkingSlot> list = new ArrayList<>();
        String sql = "SELECT * FROM parking_slots ORDER BY floor, slot_number";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.close(conn);
        }
        return list;
    }

    // ------------------------------------------------------------------ AVAILABLE SLOTS
    public List<ParkingSlot> getAvailableSlots() {
        List<ParkingSlot> list = new ArrayList<>();
        String sql = "SELECT * FROM parking_slots WHERE status = 'available' ORDER BY floor, slot_number";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.close(conn);
        }
        return list;
    }

    // ------------------------------------------------------------------ AVAILABLE BY TYPE
    public List<ParkingSlot> getAvailableSlotsByType(String type) {
        List<ParkingSlot> list = new ArrayList<>();
        String sql = "SELECT * FROM parking_slots WHERE status = 'available' AND type = ? ORDER BY floor, slot_number";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, type);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.close(conn);
        }
        return list;
    }

    // ------------------------------------------------------------------ FIND BY ID
    public ParkingSlot findById(String slotId) {
        String sql = "SELECT * FROM parking_slots WHERE slot_id = ?";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, slotId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.close(conn);
        }
        return null;
    }

    // ------------------------------------------------------------------ ADD SLOT (Admin)
    public boolean addSlot(ParkingSlot slot) {
        String sql = "INSERT INTO parking_slots (slot_id, floor, slot_number, type, rate_per_hr) VALUES (?, ?, ?, ?, ?)";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, slot.getSlotId());
            ps.setString(2, String.valueOf(slot.getFloor()));
            ps.setInt(3, slot.getSlotNumber());
            ps.setString(4, slot.getType());
            ps.setDouble(5, slot.getRatePerHour());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.close(conn);
        }
        return false;
    }

    // ------------------------------------------------------------------ REMOVE SLOT (Admin)
    public boolean removeSlot(String slotId) {
        String sql = "DELETE FROM parking_slots WHERE slot_id = ? AND status = 'available'";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, slotId);
            int rows = ps.executeUpdate();
            if (rows == 0) System.out.println("  [!] Slot is currently booked and cannot be removed.");
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.close(conn);
        }
        return false;
    }

    // ------------------------------------------------------------------ UPDATE STATUS (internal)
    public boolean updateStatus(String slotId, String status, Connection conn) throws SQLException {
        String sql = "UPDATE parking_slots SET status = ? WHERE slot_id = ?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, status);
        ps.setString(2, slotId);
        return ps.executeUpdate() > 0;
    }

    // ------------------------------------------------------------------ STATS
    public int countByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM parking_slots WHERE status = ?";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.close(conn);
        }
        return 0;
    }

    // ------------------------------------------------------------------ ROW MAPPER
    private ParkingSlot mapRow(ResultSet rs) throws SQLException {
        ParkingSlot s = new ParkingSlot();
        s.setSlotId(rs.getString("slot_id"));
        s.setFloor(rs.getString("floor").charAt(0));
        s.setSlotNumber(rs.getInt("slot_number"));
        s.setType(rs.getString("type"));
        s.setRatePerHour(rs.getDouble("rate_per_hr"));
        s.setStatus(rs.getString("status"));
        return s;
    }
}

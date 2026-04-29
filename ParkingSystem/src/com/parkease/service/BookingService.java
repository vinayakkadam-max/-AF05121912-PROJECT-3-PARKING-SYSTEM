package com.parkease.service;

import com.parkease.dao.BookingDAO;
import com.parkease.dao.ParkingSlotDAO;
import com.parkease.model.Booking;
import com.parkease.model.ParkingSlot;

import java.time.LocalDateTime;
import java.util.List;

/**
 * BookingService — Business logic layer between UI and DAO.
 * Validates input before hitting the database.
 */
public class BookingService {

    private final BookingDAO     bookingDAO = new BookingDAO();
    private final ParkingSlotDAO slotDAO    = new ParkingSlotDAO();

    /**
     * Books a slot after validating all inputs.
     * @return booking_id on success, -1 on failure.
     */
    public int bookSlot(int userId, String slotId, String vehicleNo,
                        LocalDateTime start, LocalDateTime end) {

        // Validate time range
        if (!end.isAfter(start)) {
            System.out.println("  [!] End time must be after start time.");
            return -1;
        }
        if (start.isBefore(LocalDateTime.now().minusMinutes(5))) {
            System.out.println("  [!] Cannot book a slot in the past.");
            return -1;
        }

        // Validate vehicle number (basic check)
        if (vehicleNo == null || vehicleNo.trim().isEmpty()) {
            System.out.println("  [!] Vehicle number is required.");
            return -1;
        }

        // Load slot info
        ParkingSlot slot = slotDAO.findById(slotId);
        if (slot == null) {
            System.out.println("  [!] Slot " + slotId + " does not exist.");
            return -1;
        }
        if (!slot.isAvailable()) {
            System.out.println("  [!] Slot " + slotId + " is currently booked.");
            return -1;
        }

        Booking booking = new Booking(userId, slotId, vehicleNo.trim().toUpperCase(), start, end);
        return bookingDAO.bookSlot(booking, slot.getRatePerHour());
    }

    public boolean cancelBooking(int bookingId, int userId) {
        return bookingDAO.cancelBooking(bookingId, userId);
    }

    public List<Booking> getMyBookings(int userId) {
        return bookingDAO.getBookingsByUser(userId);
    }

    public List<Booking> getAllBookings() {
        return bookingDAO.getAllBookings();
    }

    public List<ParkingSlot> getAvailableSlots() {
        return slotDAO.getAvailableSlots();
    }

    public List<ParkingSlot> getAvailableSlotsByType(String type) {
        return slotDAO.getAvailableSlotsByType(type);
    }

    public List<ParkingSlot> getAllSlots() {
        return slotDAO.getAllSlots();
    }
}

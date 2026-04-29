package com.parkease.service;

import com.parkease.dao.BookingDAO;
import com.parkease.dao.ParkingSlotDAO;
import com.parkease.dao.UserDAO;
import com.parkease.model.Booking;
import com.parkease.model.ParkingSlot;
import com.parkease.model.User;

import java.util.List;

/**
 * AdminService — Operations restricted to admin users.
 */
public class AdminService {

    private final ParkingSlotDAO slotDAO    = new ParkingSlotDAO();
    private final UserDAO        userDAO    = new UserDAO();
    private final BookingDAO     bookingDAO = new BookingDAO();

    public boolean addSlot(String slotId, char floor, int number, String type, double rate) {
        ParkingSlot slot = new ParkingSlot(slotId, floor, number, type, rate, "available");
        boolean ok = slotDAO.addSlot(slot);
        if (ok) System.out.println("  [✓] Slot " + slotId + " added successfully.");
        else    System.out.println("  [!] Failed to add slot (may already exist).");
        return ok;
    }

    public boolean removeSlot(String slotId) {
        return slotDAO.removeSlot(slotId);
    }

    public List<ParkingSlot> getAllSlots() {
        return slotDAO.getAllSlots();
    }

    public List<User> getAllUsers() {
        return userDAO.getAllUsers();
    }

    public List<Booking> getAllBookings() {
        return bookingDAO.getAllBookings();
    }

    public boolean completeBooking(int bookingId) {
        return bookingDAO.completeBooking(bookingId);
    }

    public void printStats() {
        int avail  = slotDAO.countByStatus("available");
        int booked = slotDAO.countByStatus("booked");
        System.out.println("\n  ┌─────────────────────────┐");
        System.out.printf("  │  Available slots : %-4d │%n", avail);
        System.out.printf("  │  Occupied  slots : %-4d │%n", booked);
        System.out.printf("  │  Total     slots : %-4d │%n", avail + booked);
        System.out.println("  └─────────────────────────┘");
    }
}

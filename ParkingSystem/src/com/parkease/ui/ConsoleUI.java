package com.parkease.ui;

import com.parkease.model.Booking;
import com.parkease.model.ParkingSlot;
import com.parkease.model.User;
import com.parkease.service.AdminService;
import com.parkease.service.BookingService;
import com.parkease.service.UserService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/**
 * ConsoleUI — Text-based menu interface for the Parking System.
 *
 * Menu flow:
 *   Main → Login / Register / Exit
 *   User → View Slots / Book / My Bookings / Cancel / Logout
 *   Admin → All above + Manage Slots + All Bookings + Stats
 */
public class ConsoleUI {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final String            DIVIDER = "  " + "─".repeat(56);

    private final Scanner        sc             = new Scanner(System.in);
    private final UserService    userService    = new UserService();
    private final BookingService bookingService = new BookingService();
    private final AdminService   adminService   = new AdminService();

    private User currentUser = null;

    // ================================================================ ENTRY
    public void start() {
        printBanner();
        while (true) {
            if (currentUser == null) mainMenu();
            else if (currentUser.isAdmin()) adminMenu();
            else userMenu();
        }
    }

    // ================================================================ MAIN MENU
    private void mainMenu() {
        printHeader("PARKEASE — Parking Slot Booking System");
        System.out.println("  [1] Login");
        System.out.println("  [2] Register");
        System.out.println("  [0] Exit");
        int ch = prompt();
        switch (ch) {
            case 1 -> doLogin();
            case 2 -> doRegister();
            case 0 -> { System.out.println("\n  Goodbye!\n"); System.exit(0); }
            default -> System.out.println("  [!] Invalid choice.");
        }
    }

    // ================================================================ USER MENU
    private void userMenu() {
        printHeader("Welcome, " + currentUser.getFullName());
        System.out.println("  [1] View Available Slots");
        System.out.println("  [2] Book a Slot");
        System.out.println("  [3] My Bookings");
        System.out.println("  [4] Cancel a Booking");
        System.out.println("  [0] Logout");
        int ch = prompt();
        switch (ch) {
            case 1 -> viewAvailableSlots();
            case 2 -> doBookSlot();
            case 3 -> viewMyBookings();
            case 4 -> doCancelBooking();
            case 0 -> { currentUser = null; System.out.println("  Logged out."); }
            default -> System.out.println("  [!] Invalid choice.");
        }
    }

    // ================================================================ ADMIN MENU
    private void adminMenu() {
        printHeader("Admin Panel — " + currentUser.getFullName());
        System.out.println("  [1] View All Slots");
        System.out.println("  [2] Add a Slot");
        System.out.println("  [3] Remove a Slot");
        System.out.println("  [4] View All Bookings");
        System.out.println("  [5] Complete a Booking");
        System.out.println("  [6] System Statistics");
        System.out.println("  [0] Logout");
        int ch = prompt();
        switch (ch) {
            case 1 -> viewAllSlots();
            case 2 -> doAddSlot();
            case 3 -> doRemoveSlot();
            case 4 -> viewAllBookings();
            case 5 -> doCompleteBooking();
            case 6 -> adminService.printStats();
            case 0 -> { currentUser = null; System.out.println("  Logged out."); }
            default -> System.out.println("  [!] Invalid choice.");
        }
    }

    // ================================================================ AUTH
    private void doLogin() {
        printHeader("Login");
        System.out.print("  Email    : "); String email = sc.nextLine();
        System.out.print("  Password : "); String pwd   = sc.nextLine();
        currentUser = userService.login(email, pwd);
        if (currentUser != null)
            System.out.println("  [✓] Logged in as " + currentUser.getRole() + ": " + currentUser.getFullName());
    }

    private void doRegister() {
        printHeader("Register");
        System.out.print("  Full Name : "); String name  = sc.nextLine();
        System.out.print("  Email     : "); String email = sc.nextLine();
        System.out.print("  Phone     : "); String phone = sc.nextLine();
        System.out.print("  Password  : "); String pwd   = sc.nextLine();
        userService.register(name, email, pwd, phone);
    }

    // ================================================================ BOOKING FLOWS
    private void viewAvailableSlots() {
        printHeader("Available Slots");
        List<ParkingSlot> slots = bookingService.getAvailableSlots();
        if (slots.isEmpty()) { System.out.println("  No slots available right now."); return; }
        printSlotHeader();
        slots.forEach(s -> System.out.println("  " + s));
        System.out.println(DIVIDER);
    }

    private void doBookSlot() {
        printHeader("Book a Slot");
        viewAvailableSlots();
        System.out.print("  Enter Slot ID (e.g. A-03) : "); String slotId = sc.nextLine().trim().toUpperCase();
        System.out.print("  Vehicle Number             : "); String vehicle = sc.nextLine().trim();
        System.out.print("  Start (yyyy-MM-dd HH:mm)   : "); String startStr = sc.nextLine();
        System.out.print("  End   (yyyy-MM-dd HH:mm)   : "); String endStr   = sc.nextLine();

        try {
            LocalDateTime start = LocalDateTime.parse(startStr, FMT);
            LocalDateTime end   = LocalDateTime.parse(endStr,   FMT);
            bookingService.bookSlot(currentUser.getUserId(), slotId, vehicle, start, end);
        } catch (DateTimeParseException e) {
            System.out.println("  [!] Invalid date format. Use: yyyy-MM-dd HH:mm");
        }
    }

    private void viewMyBookings() {
        printHeader("My Bookings");
        List<Booking> list = bookingService.getMyBookings(currentUser.getUserId());
        if (list.isEmpty()) { System.out.println("  No bookings found."); return; }
        printBookingHeader();
        list.forEach(b -> System.out.println("  " + b));
        System.out.println(DIVIDER);
    }

    private void doCancelBooking() {
        viewMyBookings();
        System.out.print("  Enter Booking ID to cancel : "); 
        try {
            int id = Integer.parseInt(sc.nextLine().trim());
            bookingService.cancelBooking(id, currentUser.getUserId());
        } catch (NumberFormatException e) {
            System.out.println("  [!] Invalid booking ID.");
        }
    }

    // ================================================================ ADMIN FLOWS
    private void viewAllSlots() {
        printHeader("All Parking Slots");
        printSlotHeader();
        adminService.getAllSlots().forEach(s -> System.out.println("  " + s));
        System.out.println(DIVIDER);
    }

    private void doAddSlot() {
        printHeader("Add New Slot");
        System.out.print("  Floor (A/B/C)          : "); char floor = sc.nextLine().trim().toUpperCase().charAt(0);
        System.out.print("  Slot Number            : "); int num = Integer.parseInt(sc.nextLine().trim());
        System.out.print("  Type (car/bike/ev)     : "); String type = sc.nextLine().trim().toLowerCase();
        System.out.print("  Rate per hour (₹)      : "); double rate = Double.parseDouble(sc.nextLine().trim());
        String slotId = floor + "-" + String.format("%02d", num);
        adminService.addSlot(slotId, floor, num, type, rate);
    }

    private void doRemoveSlot() {
        printHeader("Remove Slot");
        System.out.print("  Enter Slot ID to remove : "); String id = sc.nextLine().trim().toUpperCase();
        adminService.removeSlot(id);
    }

    private void viewAllBookings() {
        printHeader("All Bookings");
        printBookingHeader();
        adminService.getAllBookings().forEach(b -> System.out.println("  " + b));
        System.out.println(DIVIDER);
    }

    private void doCompleteBooking() {
        viewAllBookings();
        System.out.print("  Enter Booking ID to mark complete : ");
        try {
            int id = Integer.parseInt(sc.nextLine().trim());
            boolean ok = adminService.completeBooking(id);
            System.out.println(ok ? "  [✓] Booking #" + id + " marked as completed." : "  [!] Failed.");
        } catch (NumberFormatException e) {
            System.out.println("  [!] Invalid booking ID.");
        }
    }

    // ================================================================ DISPLAY HELPERS
    private int prompt() {
        System.out.print("\n  Choice → ");
        try { return Integer.parseInt(sc.nextLine().trim()); }
        catch (NumberFormatException e) { return -1; }
    }

    private void printBanner() {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════════════════╗");
        System.out.println("  ║       🅿️  PARKEASE — JDBC Parking System             ║");
        System.out.println("  ║          Java + JDBC + MySQL | Semester Project       ║");
        System.out.println("  ╚══════════════════════════════════════════════════════╝");
        System.out.println();
    }

    private void printHeader(String title) {
        System.out.println("\n" + DIVIDER);
        System.out.println("  " + title);
        System.out.println(DIVIDER);
    }

    private void printSlotHeader() {
        System.out.println("  Slot ID | Type     | Rate     | Status");
        System.out.println("  " + "─".repeat(45));
    }

    private void printBookingHeader() {
        System.out.println("  #ID | Slot   | Vehicle       | Start → End                  | ₹     | Status");
        System.out.println("  " + "─".repeat(80));
    }
}

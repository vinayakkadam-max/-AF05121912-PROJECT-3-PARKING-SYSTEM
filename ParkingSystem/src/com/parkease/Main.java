package com.parkease;

import com.parkease.ui.ConsoleUI;
import com.parkease.util.DBConnection;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Main — Entry point for ParkEase Parking System.
 *
 * HOW TO RUN:
 *   1. Run schema.sql in MySQL to create the database and seed data.
 *   2. Update DBConnection.java with your MySQL username and password.
 *   3. Add mysql-connector-java-8.x.x.jar to your classpath.
 *   4. Compile:
 *        javac -cp ".;mysql-connector-java-8.x.x.jar" -d out src/com/parkease/**\/*.java
 *   5. Run:
 *        java -cp ".;out;mysql-connector-java-8.x.x.jar" com.parkease.Main
 *
 * Default login credentials (from schema.sql seed):
 *   Admin → admin@parkease.com / admin123
 *   User  → arjun@example.com  / user123
 */
public class Main {
    public static void main(String[] args) {
        // Verify DB connection on startup
        System.out.println("  Connecting to database...");
        try (Connection conn = DBConnection.getConnection()) {
            System.out.println("  [✓] Database connected successfully.");
        } catch (SQLException e) {
            System.err.println("  [✗] Cannot connect to database.");
            System.err.println("      → Check your MySQL server is running.");
            System.err.println("      → Verify credentials in DBConnection.java");
            System.exit(1);
        }

        // Launch the console interface
        new ConsoleUI().start();
    }
}

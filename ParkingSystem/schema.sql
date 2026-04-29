-- ============================================
-- Parking Slot Booking System - Database Schema
-- Run this in MySQL before starting the app
-- ============================================

CREATE DATABASE IF NOT EXISTS parkease;
USE parkease;

-- Users Table
CREATE TABLE IF NOT EXISTS users (
    user_id      INT AUTO_INCREMENT PRIMARY KEY,
    full_name    VARCHAR(100) NOT NULL,
    email        VARCHAR(100) NOT NULL UNIQUE,
    password     VARCHAR(255) NOT NULL,  -- store hashed password
    phone        VARCHAR(15),
    role         ENUM('user', 'admin') DEFAULT 'user',
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Parking Slots Table
CREATE TABLE IF NOT EXISTS parking_slots (
    slot_id      VARCHAR(10) PRIMARY KEY,   -- e.g. A-01, B-07
    floor        CHAR(1) NOT NULL,
    slot_number  INT NOT NULL,
    type         ENUM('car', 'bike', 'ev', 'handicap') DEFAULT 'car',
    rate_per_hr  DECIMAL(6,2) NOT NULL DEFAULT 30.00,
    status       ENUM('available', 'booked') DEFAULT 'available',
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Bookings Table
CREATE TABLE IF NOT EXISTS bookings (
    booking_id   INT AUTO_INCREMENT PRIMARY KEY,
    user_id      INT NOT NULL,
    slot_id      VARCHAR(10) NOT NULL,
    vehicle_no   VARCHAR(20) NOT NULL,
    start_time   DATETIME NOT NULL,
    end_time     DATETIME NOT NULL,
    amount       DECIMAL(8,2),
    status       ENUM('active', 'completed', 'cancelled') DEFAULT 'active',
    booked_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (slot_id) REFERENCES parking_slots(slot_id) ON DELETE CASCADE
);

-- ============================================
-- Seed Data
-- ============================================

-- Admin user (password: admin123)
INSERT IGNORE INTO users (full_name, email, password, phone, role)
VALUES ('Admin User', 'admin@parkease.com', 'admin123', '9999999999', 'admin');

-- Regular user (password: user123)
INSERT IGNORE INTO users (full_name, email, password, phone, role)
VALUES ('Arjun Kumar', 'arjun@example.com', 'user123', '9876543210', 'user');

-- Parking Slots: Floor A (Cars)
INSERT IGNORE INTO parking_slots (slot_id, floor, slot_number, type, rate_per_hr) VALUES
('A-01','A',1,'car',30.00), ('A-02','A',2,'car',30.00), ('A-03','A',3,'car',30.00),
('A-04','A',4,'car',30.00), ('A-05','A',5,'car',30.00), ('A-06','A',6,'car',30.00),
('A-07','A',7,'car',30.00), ('A-08','A',8,'car',30.00), ('A-09','A',9,'car',30.00),
('A-10','A',10,'car',30.00);

-- Floor B (Bikes)
INSERT IGNORE INTO parking_slots (slot_id, floor, slot_number, type, rate_per_hr) VALUES
('B-01','B',1,'bike',15.00), ('B-02','B',2,'bike',15.00), ('B-03','B',3,'bike',15.00),
('B-04','B',4,'bike',15.00), ('B-05','B',5,'bike',15.00), ('B-06','B',6,'bike',15.00),
('B-07','B',7,'bike',15.00), ('B-08','B',8,'bike',15.00), ('B-09','B',9,'bike',15.00),
('B-10','B',10,'bike',15.00);

-- Floor C (EV Charging)
INSERT IGNORE INTO parking_slots (slot_id, floor, slot_number, type, rate_per_hr) VALUES
('C-01','C',1,'ev',50.00), ('C-02','C',2,'ev',50.00), ('C-03','C',3,'ev',50.00),
('C-04','C',4,'ev',50.00), ('C-05','C',5,'ev',50.00);

-- InnSync Hotel Management & Booking System Database Schema (SQL)
-- Developed by: Ayush Dash
-- Database Engine: SQLite

-- 1. Rooms Table
CREATE TABLE IF NOT EXISTS rooms (
    room_number VARCHAR(20) PRIMARY KEY,
    room_type VARCHAR(50) NOT NULL,
    price_per_night DOUBLE NOT NULL,
    is_available BOOLEAN NOT NULL DEFAULT 1
);

-- 2. Customers Table
CREATE TABLE IF NOT EXISTS customers (
    customer_id VARCHAR(50) PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    contact_number VARCHAR(30) NOT NULL,
    email VARCHAR(100)
);

-- 3. Bookings Table
CREATE TABLE IF NOT EXISTS bookings (
    booking_id VARCHAR(50) PRIMARY KEY,
    customer_id VARCHAR(50) NOT NULL,
    room_number VARCHAR(20) NOT NULL,
    nights INT NOT NULL,
    total_amount DOUBLE NOT NULL,
    booking_date VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id),
    FOREIGN KEY (room_number) REFERENCES rooms(room_number)
);

-- Initial Rooms Seed Data
INSERT OR IGNORE INTO rooms (room_number, room_type, price_per_night, is_available) VALUES 
('101', 'Single Room', 1500.0, 1),
('102', 'Single Room', 1500.0, 1),
('201', 'Double Room', 2800.0, 1),
('202', 'Double Room', 2800.0, 1),
('301', 'Suite Room', 5500.0, 1),
('302', 'Suite Room', 5500.0, 1);

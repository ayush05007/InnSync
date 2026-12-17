package service;

import exception.BookingException;
import model.*;

import java.io.File;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

// Database service managing SQL operations via JDBC
// Developed by: Ayush Dash
public class DatabaseService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private final String dbUrl;

    public DatabaseService(String dbFilePath) {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("SQLite JDBC Driver not found: " + e.getMessage());
        }
        File dbFile = new File(dbFilePath);
        File parentDir = dbFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }
        this.dbUrl = "jdbc:sqlite:" + dbFilePath;
        initDatabase();
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(dbUrl);
    }

    // Initialize SQL tables
    public final void initDatabase() {
        String createRoomsSql = "CREATE TABLE IF NOT EXISTS rooms ("
                + "room_number VARCHAR(20) PRIMARY KEY, "
                + "room_type VARCHAR(50) NOT NULL, "
                + "price_per_night DOUBLE NOT NULL, "
                + "is_available BOOLEAN NOT NULL"
                + ");";

        String createCustomersSql = "CREATE TABLE IF NOT EXISTS customers ("
                + "customer_id VARCHAR(50) PRIMARY KEY, "
                + "full_name VARCHAR(100) NOT NULL, "
                + "contact_number VARCHAR(30) NOT NULL, "
                + "email VARCHAR(100)"
                + ");";

        String createBookingsSql = "CREATE TABLE IF NOT EXISTS bookings ("
                + "booking_id VARCHAR(50) PRIMARY KEY, "
                + "customer_id VARCHAR(50) NOT NULL, "
                + "room_number VARCHAR(20) NOT NULL, "
                + "nights INT NOT NULL, "
                + "total_amount DOUBLE NOT NULL, "
                + "booking_date VARCHAR(20) NOT NULL, "
                + "status VARCHAR(20) NOT NULL, "
                + "FOREIGN KEY (customer_id) REFERENCES customers(customer_id), "
                + "FOREIGN KEY (room_number) REFERENCES rooms(room_number)"
                + ");";

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(createRoomsSql);
            stmt.execute(createCustomersSql);
            stmt.execute(createBookingsSql);

            // Seed default rooms if empty
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) AS total FROM rooms;");
            if (rs.next() && rs.getInt("total") == 0) {
                seedInitialRooms(conn);
            }
        } catch (SQLException e) {
            System.err.println("Database initialization error: " + e.getMessage());
        }
    }

    private void seedInitialRooms(Connection conn) {
        String insertSql = "INSERT INTO rooms (room_number, room_type, price_per_night, is_available) VALUES (?, ?, ?, ?);";
        try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
            Object[][] defaultRooms = {
                {"101", "Single Room", 1500.0, true},
                {"102", "Single Room", 1500.0, true},
                {"201", "Double Room", 2800.0, true},
                {"202", "Double Room", 2800.0, true},
                {"301", "Suite Room", 5500.0, true},
                {"302", "Suite Room", 5500.0, true}
            };

            for (Object[] r : defaultRooms) {
                pstmt.setString(1, (String) r[0]);
                pstmt.setString(2, (String) r[1]);
                pstmt.setDouble(3, (Double) r[2]);
                pstmt.setBoolean(4, (Boolean) r[3]);
                pstmt.executeUpdate();
            }
        } catch (SQLException e) {
            System.err.println("Error seeding rooms into SQL database: " + e.getMessage());
        }
    }

    // Load all records from SQL database into Hotel
    public void loadData(Hotel hotel) {
        loadRooms(hotel);
        loadCustomers(hotel);
        loadBookings(hotel);
    }

    public void loadRooms(Hotel hotel) {
        String sql = "SELECT room_number, room_type, price_per_night, is_available FROM rooms;";
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String num = rs.getString("room_number");
                String type = rs.getString("room_type");
                double price = rs.getDouble("price_per_night");
                boolean available = rs.getBoolean("is_available");

                Room room;
                if (type.equalsIgnoreCase("Single Room") || type.equalsIgnoreCase("Single")) {
                    room = new SingleRoom(num, price, available);
                } else if (type.equalsIgnoreCase("Double Room") || type.equalsIgnoreCase("Double")) {
                    room = new DoubleRoom(num, price, available);
                } else if (type.equalsIgnoreCase("Suite Room") || type.equalsIgnoreCase("Suite")) {
                    room = new SuiteRoom(num, price, available);
                } else {
                    room = new SingleRoom(num, price, available);
                }

                try {
                    hotel.addRoom(room);
                } catch (BookingException ignored) {
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL error loading rooms: " + e.getMessage());
        }
    }

    public void loadCustomers(Hotel hotel) {
        String sql = "SELECT customer_id, full_name, contact_number, email FROM customers;";
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String id = rs.getString("customer_id");
                String name = rs.getString("full_name");
                String contact = rs.getString("contact_number");
                String email = rs.getString("email");

                Customer customer = new Customer(id, name, contact, email);
                try {
                    hotel.registerCustomer(customer);
                } catch (BookingException ignored) {
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL error loading customers: " + e.getMessage());
        }
    }

    public void loadBookings(Hotel hotel) {
        String sql = "SELECT booking_id, customer_id, room_number, nights, total_amount, booking_date, status FROM bookings;";
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String bookingId = rs.getString("booking_id");
                String customerId = rs.getString("customer_id");
                String roomNumber = rs.getString("room_number");
                int nights = rs.getInt("nights");
                LocalDate date = LocalDate.parse(rs.getString("booking_date"), DATE_FORMATTER);
                BookingStatus status = BookingStatus.valueOf(rs.getString("status").toUpperCase());

                Customer customer = hotel.searchCustomer(customerId);
                Room room = hotel.searchRoom(roomNumber);

                if (customer != null && room != null) {
                    Booking booking = new Booking(bookingId, customer, room, nights, date, status);
                    hotel.restoreBookingFromStorage(booking);

                    if (status == BookingStatus.ACTIVE) {
                        room.markAsBooked();
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("SQL error loading bookings: " + e.getMessage());
        }
    }

    public void saveRoom(Room room) {
        String sql = "INSERT OR REPLACE INTO rooms (room_number, room_type, price_per_night, is_available) VALUES (?, ?, ?, ?);";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, room.getRoomNumber());
            pstmt.setString(2, room.getRoomType());
            pstmt.setDouble(3, room.getPricePerNight());
            pstmt.setBoolean(4, room.isAvailable());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("SQL error saving room: " + e.getMessage());
        }
    }

    public void saveCustomer(Customer customer) {
        String sql = "INSERT OR REPLACE INTO customers (customer_id, full_name, contact_number, email) VALUES (?, ?, ?, ?);";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, customer.getCustomerId());
            pstmt.setString(2, customer.getFullName());
            pstmt.setString(3, customer.getContactNumber());
            pstmt.setString(4, customer.getEmail());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("SQL error saving customer: " + e.getMessage());
        }
    }

    public void saveBooking(Booking booking) {
        String sql = "INSERT OR REPLACE INTO bookings (booking_id, customer_id, room_number, nights, total_amount, booking_date, status) VALUES (?, ?, ?, ?, ?, ?, ?);";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, booking.getBookingId());
            pstmt.setString(2, booking.getCustomer().getCustomerId());
            pstmt.setString(3, booking.getRoom().getRoomNumber());
            pstmt.setInt(4, booking.getNights());
            pstmt.setDouble(5, booking.getTotalAmount());
            pstmt.setString(6, booking.getFormattedDate());
            pstmt.setString(7, booking.getStatus().name());
            pstmt.executeUpdate();

            // Also update room availability in SQL database
            updateRoomAvailability(booking.getRoom().getRoomNumber(), booking.getRoom().isAvailable());
        } catch (SQLException e) {
            System.err.println("SQL error saving booking: " + e.getMessage());
        }
    }

    public void updateRoomAvailability(String roomNumber, boolean isAvailable) {
        String sql = "UPDATE rooms SET is_available = ? WHERE room_number = ?;";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setBoolean(1, isAvailable);
            pstmt.setString(2, roomNumber);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("SQL error updating room availability: " + e.getMessage());
        }
    }

    public void updateBookingStatus(String bookingId, String status) {
        String sql = "UPDATE bookings SET status = ? WHERE booking_id = ?;";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setString(2, bookingId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("SQL error updating booking status: " + e.getMessage());
        }
    }

    public void saveAll(Hotel hotel) {
        for (Room r : hotel.getAllRooms()) {
            saveRoom(r);
        }
        for (Customer c : hotel.getAllCustomers()) {
            saveCustomer(c);
        }
        for (Booking b : hotel.getAllBookings()) {
            saveBooking(b);
        }
    }
}

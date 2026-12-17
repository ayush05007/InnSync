package service;

import exception.BookingException;
import model.Booking;
import model.BookingStatus;
import model.Customer;
import model.Room;

import java.util.*;

// InnSync management class
// Developed by: Ayush Dash
public class Hotel {

    private final String hotelName;
    
    // Internal collections
    private final Map<String, Room> roomMap = new LinkedHashMap<>();
    private final Map<String, Customer> customerMap = new LinkedHashMap<>();
    private final Map<String, Booking> bookingMap = new LinkedHashMap<>();

    public Hotel(String hotelName) {
        if (hotelName == null || hotelName.trim().isEmpty()) {
            this.hotelName = "InnSync";
        } else {
            this.hotelName = hotelName.trim();
        }
    }

    public String getHotelName() {
        return hotelName;
    }

    // --- Room Operations ---

    public void addRoom(Room room) throws BookingException {
        if (room == null) {
            throw new BookingException("Room cannot be null.");
        }
        String key = room.getRoomNumber().toUpperCase();
        if (roomMap.containsKey(key)) {
            throw new BookingException("Room " + room.getRoomNumber() + " already exists.");
        }
        roomMap.put(key, room);
    }

    // Overloaded search 1: search by room number
    public Room searchRoom(String roomNumber) {
        if (roomNumber == null) return null;
        return roomMap.get(roomNumber.trim().toUpperCase());
    }

    // Overloaded search 2: search by room category
    public List<Room> searchRooms(String roomType) {
        List<Room> result = new ArrayList<>();
        if (roomType == null || roomType.trim().isEmpty()) return result;
        String query = roomType.trim().toLowerCase();
        for (Room r : roomMap.values()) {
            if (r.getRoomType().toLowerCase().contains(query)) {
                result.add(r);
            }
        }
        return result;
    }

    public List<Room> getAllRooms() {
        return new ArrayList<>(roomMap.values());
    }

    // Overloaded availability check 1: all available rooms
    public List<Room> getAvailableRooms() {
        List<Room> available = new ArrayList<>();
        for (Room r : roomMap.values()) {
            if (r.isAvailable()) {
                available.add(r);
            }
        }
        return available;
    }

    // Overloaded availability check 2: filter by type
    public List<Room> getAvailableRooms(String roomType) {
        List<Room> available = new ArrayList<>();
        if (roomType == null) return available;
        String query = roomType.trim().toLowerCase();
        for (Room r : roomMap.values()) {
            if (r.isAvailable() && r.getRoomType().toLowerCase().contains(query)) {
                available.add(r);
            }
        }
        return available;
    }

    // --- Customer Operations ---

    public void registerCustomer(Customer customer) throws BookingException {
        if (customer == null) {
            throw new BookingException("Customer cannot be null.");
        }
        String key = customer.getCustomerId().toUpperCase();
        if (customerMap.containsKey(key)) {
            throw new BookingException("Customer ID " + customer.getCustomerId() + " already exists.");
        }
        customerMap.put(key, customer);
    }

    public Customer searchCustomer(String customerId) {
        if (customerId == null) return null;
        return customerMap.get(customerId.trim().toUpperCase());
    }

    public List<Customer> getAllCustomers() {
        return new ArrayList<>(customerMap.values());
    }

    // --- Booking Operations ---

    public void addBooking(Booking booking) throws BookingException {
        if (booking == null) {
            throw new BookingException("Booking cannot be null.");
        }
        String bKey = booking.getBookingId().toUpperCase();
        if (bookingMap.containsKey(bKey)) {
            throw new BookingException("Booking ID " + booking.getBookingId() + " already exists.");
        }

        Room room = booking.getRoom();
        if (booking.isActive()) {
            if (!room.isAvailable()) {
                throw new BookingException("Room " + room.getRoomNumber() + " is currently occupied.");
            }
            room.markAsBooked();
        }

        bookingMap.put(bKey, booking);
    }

    public void restoreBookingFromStorage(Booking booking) {
        bookingMap.put(booking.getBookingId().toUpperCase(), booking);
    }

    public Booking getBooking(String bookingId) throws BookingException {
        if (bookingId == null) {
            throw new BookingException("Booking ID cannot be null.");
        }
        Booking b = bookingMap.get(bookingId.trim().toUpperCase());
        if (b == null) {
            throw new BookingException("No booking found with ID: " + bookingId);
        }
        return b;
    }

    public void cancelBooking(String bookingId) throws BookingException {
        Booking booking = getBooking(bookingId);
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BookingException("Booking " + bookingId + " is already cancelled.");
        }
        booking.cancelBooking();
    }

    public List<Booking> getAllBookings() {
        return new ArrayList<>(bookingMap.values());
    }

    public List<Booking> getActiveBookings() {
        List<Booking> active = new ArrayList<>();
        for (Booking b : bookingMap.values()) {
            if (b.isActive()) {
                active.add(b);
            }
        }
        return active;
    }
}

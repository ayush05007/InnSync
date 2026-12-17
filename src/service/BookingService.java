package service;

import exception.BookingException;
import model.Booking;
import model.Customer;
import model.Room;

import java.util.List;

// Service coordinating booking transactions and ID generation
// Developed by: Ayush Dash
public class BookingService {

    private final Hotel hotel;
    private int nextBookingNumber = 1001;

    public BookingService(Hotel hotel) {
        this.hotel = hotel;
        updateNextBookingNumber();
    }

    // Determine the next sequential booking ID based on existing records
    public final void updateNextBookingNumber() {
        int maxId = 1000;
        for (Booking b : hotel.getAllBookings()) {
            String id = b.getBookingId();
            if (id.startsWith("BK-")) {
                try {
                    int num = Integer.parseInt(id.substring(3));
                    if (num > maxId) {
                        maxId = num;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        this.nextBookingNumber = maxId + 1;
    }

    public synchronized String generateBookingId() {
        return "BK-" + (nextBookingNumber++);
    }

    public Booking createBooking(String customerId, String roomNumber, int nights) throws BookingException {
        if (customerId == null || customerId.trim().isEmpty()) {
            throw new BookingException("Customer ID is required.");
        }
        Customer customer = hotel.searchCustomer(customerId.trim());
        if (customer == null) {
            throw new BookingException("Customer ID " + customerId + " not found. Please register first.");
        }

        if (roomNumber == null || roomNumber.trim().isEmpty()) {
            throw new BookingException("Room number is required.");
        }
        Room room = hotel.searchRoom(roomNumber.trim());
        if (room == null) {
            throw new BookingException("Room " + roomNumber + " does not exist.");
        }

        if (!room.isAvailable()) {
            throw new BookingException("Room " + roomNumber + " is already occupied.");
        }

        if (nights <= 0) {
            throw new BookingException("Nights must be at least 1.");
        }

        String bookingId = generateBookingId();
        Booking booking = new Booking(bookingId, customer, room, nights);
        hotel.addBooking(booking);
        return booking;
    }

    public void cancelBooking(String bookingId) throws BookingException {
        hotel.cancelBooking(bookingId);
    }

    public Booking findBooking(String bookingId) throws BookingException {
        return hotel.getBooking(bookingId);
    }

    public List<Booking> listAllBookings() {
        return hotel.getAllBookings();
    }
}

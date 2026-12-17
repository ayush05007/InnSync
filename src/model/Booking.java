package model;

import exception.BookingException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

// Booking class holding reservation details and implementing Billable interface
// Developed by: Ayush Dash
public class Booking implements Billable {
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private String bookingId;
    private Customer customer;
    private Room room;
    private int nights;
    private double totalAmount;
    private LocalDate bookingDate;
    private BookingStatus status;

    // New booking constructor
    public Booking(String bookingId, Customer customer, Room room, int nights) throws BookingException {
        this(bookingId, customer, room, nights, LocalDate.now(), BookingStatus.ACTIVE);
    }

    // Constructor used during file reload
    public Booking(String bookingId, Customer customer, Room room, int nights, 
                   LocalDate bookingDate, BookingStatus status) throws BookingException {
        if (bookingId == null || bookingId.trim().isEmpty()) {
            throw new BookingException("Booking ID cannot be empty.");
        }
        if (customer == null) {
            throw new BookingException("Valid customer is required for booking.");
        }
        if (room == null) {
            throw new BookingException("Valid room is required for booking.");
        }
        if (nights <= 0) {
            throw new BookingException("Number of nights must be at least 1.");
        }

        this.bookingId = bookingId.trim().toUpperCase();
        this.customer = customer;
        this.room = room;
        this.nights = nights;
        this.bookingDate = (bookingDate != null) ? bookingDate : LocalDate.now();
        this.status = (status != null) ? status : BookingStatus.ACTIVE;
        
        // Polymorphic call: calculates price based on specific room subclass
        this.totalAmount = room.calculatePrice(nights);
    }

    // Cancel this reservation
    public void cancelBooking() throws BookingException {
        if (this.status == BookingStatus.CANCELLED) {
            throw new BookingException("Booking " + bookingId + " is already cancelled.");
        }
        this.status = BookingStatus.CANCELLED;
        this.room.markAsAvailable();
    }

    // Implementation of Billable interface
    @Override
    public String getBillableId() {
        return bookingId;
    }

    @Override
    public double calculateTotalAmount() {
        return totalAmount;
    }

    @Override
    public String getBillDetails() {
        return "Room " + room.getRoomNumber() + " (" + room.getRoomType() + ") x " + nights + " nights = INR " + totalAmount;
    }

    public String getBookingId() {
        return bookingId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Room getRoom() {
        return room;
    }

    public int getNights() {
        return nights;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public LocalDate getBookingDate() {
        return bookingDate;
    }

    public String getFormattedDate() {
        return bookingDate.format(DATE_FORMATTER);
    }

    public BookingStatus getStatus() {
        return status;
    }

    public boolean isActive() {
        return this.status == BookingStatus.ACTIVE;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Booking booking = (Booking) o;
        return Objects.equals(bookingId, booking.bookingId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(bookingId);
    }

    @Override
    public String toString() {
        return "Booking " + bookingId + " | Guest: " + customer.getFullName() + " | Room: " + room.getRoomNumber() + " | Nights: " + nights + " | Total: INR " + totalAmount + " | Status: " + status;
    }
}

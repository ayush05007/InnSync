package model;

// Abstract base class representing a generic hotel room
// Developed by: Ayush Dash
public abstract class Room {
    
    // Encapsulated fields
    private String roomNumber;
    private double pricePerNight;
    private boolean isAvailable;

    // Overloaded constructor - default available
    public Room(String roomNumber, double pricePerNight) {
        this(roomNumber, pricePerNight, true);
    }

    // Overloaded constructor with availability
    public Room(String roomNumber, double pricePerNight, boolean isAvailable) {
        if (roomNumber == null || roomNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Room number cannot be empty.");
        }
        if (pricePerNight <= 0) {
            throw new IllegalArgumentException("Price per night must be greater than zero.");
        }
        this.roomNumber = roomNumber.trim();
        this.pricePerNight = pricePerNight;
        this.isAvailable = isAvailable;
    }

    // Abstract methods to be implemented by specific room types
    public abstract String getRoomType();
    public abstract String getDescription();
    public abstract double calculatePrice(int nights);

    public String getRoomNumber() {
        return roomNumber;
    }

    public double getPricePerNight() {
        return pricePerNight;
    }

    public void setPricePerNight(double pricePerNight) {
        if (pricePerNight > 0) {
            this.pricePerNight = pricePerNight;
        }
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    // Mark room as occupied
    public void markAsBooked() {
        this.isAvailable = false;
    }

    // Mark room as free
    public void markAsAvailable() {
        this.isAvailable = true;
    }

    public void setAvailable(boolean available) {
        this.isAvailable = available;
    }

    @Override
    public String toString() {
        return "Room " + roomNumber + " (" + getRoomType() + ") - Rate: INR " + pricePerNight + " - Status: " + (isAvailable ? "Available" : "Occupied");
    }
}

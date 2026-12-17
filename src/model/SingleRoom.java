package model;

// Single room subclass
public class SingleRoom extends Room {
    
    private final String bedType = "Single Bed";
    private final int maxGuests = 1;

    public SingleRoom(String roomNumber, double pricePerNight) {
        super(roomNumber, pricePerNight);
    }

    public SingleRoom(String roomNumber, double pricePerNight, boolean isAvailable) {
        super(roomNumber, pricePerNight, isAvailable);
    }

    @Override
    public String getRoomType() {
        return "Single Room";
    }

    @Override
    public String getDescription() {
        return "Single room with 1 single bed, work desk, and attached bath (Max: 1 guest)";
    }

    @Override
    public double calculatePrice(int nights) {
        if (nights <= 0) {
            throw new IllegalArgumentException("Nights must be positive.");
        }
        return getPricePerNight() * nights;
    }

    public String getBedType() {
        return bedType;
    }

    public int getMaxGuests() {
        return maxGuests;
    }
}

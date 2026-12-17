package model;

// Double room subclass
public class DoubleRoom extends Room {
    
    private final String bedType = "Queen/King Bed";
    private final int maxGuests = 2;

    public DoubleRoom(String roomNumber, double pricePerNight) {
        super(roomNumber, pricePerNight);
    }

    public DoubleRoom(String roomNumber, double pricePerNight, boolean isAvailable) {
        super(roomNumber, pricePerNight, isAvailable);
    }

    @Override
    public String getRoomType() {
        return "Double Room";
    }

    @Override
    public String getDescription() {
        return "Double room with Queen/King bed, TV, and balcony view (Max: 2 guests)";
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

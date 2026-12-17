package model;

// Luxury suite room subclass
public class SuiteRoom extends Room {
    
    private final String bedType = "King Bed + Living Area";
    private final int maxGuests = 4;
    private final boolean complimentaryBreakfast = true;

    public SuiteRoom(String roomNumber, double pricePerNight) {
        super(roomNumber, pricePerNight);
    }

    public SuiteRoom(String roomNumber, double pricePerNight, boolean isAvailable) {
        super(roomNumber, pricePerNight, isAvailable);
    }

    @Override
    public String getRoomType() {
        return "Suite Room";
    }

    @Override
    public String getDescription() {
        return "Luxury suite with King bed, separate living hall, jacuzzi and breakfast (Max: 4 guests)";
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

    public boolean hasComplimentaryBreakfast() {
        return complimentaryBreakfast;
    }
}

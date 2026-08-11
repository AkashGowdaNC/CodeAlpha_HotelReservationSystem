package com.codealpha.hotel;

/**
 * The room categories offered by the hotel.
 *
 * An enum is used instead of plain Strings because the categories are a fixed,
 * known set. The price and description travel WITH the category, so the price
 * of a Deluxe room is defined in exactly one place in the whole project.
 */
public enum RoomType {

    STANDARD("Standard", 2500.00, 2, "Queen bed, AC, WiFi, attached bathroom"),
    DELUXE  ("Deluxe",   4200.00, 3, "King bed, balcony, minibar, city view"),
    SUITE   ("Suite",    7800.00, 4, "Living area, king bed, jacuzzi, breakfast included");

    private final String label;
    private final double pricePerNight;
    private final int maxOccupancy;
    private final String description;

    RoomType(String label, double pricePerNight, int maxOccupancy, String description) {
        this.label = label;
        this.pricePerNight = pricePerNight;
        this.maxOccupancy = maxOccupancy;
        this.description = description;
    }

    public String getLabel()        { return label; }
    public double getPricePerNight() { return pricePerNight; }
    public int getMaxOccupancy()    { return maxOccupancy; }
    public String getDescription()  { return description; }

    /** Converts user text such as "deluxe" or "2" into a RoomType, or null. */
    public static RoomType fromInput(String input) {
        if (input == null) {
            return null;
        }
        String value = input.trim().toUpperCase();
        for (RoomType type : values()) {
            if (type.name().equals(value) || type.label.toUpperCase().equals(value)) {
                return type;
            }
        }
        if (value.equals("1")) return STANDARD;
        if (value.equals("2")) return DELUXE;
        if (value.equals("3")) return SUITE;
        return null;
    }
}

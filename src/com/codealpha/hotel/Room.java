package com.codealpha.hotel;

/**
 * A physical room in the hotel. It knows its number, category and floor -
 * but NOT whether it is booked. Availability depends on the dates being asked
 * about, so that question is answered by the Hotel class instead.
 */
public class Room {

    private final String roomNumber;
    private final RoomType type;
    private final int floor;

    public Room(String roomNumber, RoomType type, int floor) {
        this.roomNumber = roomNumber;
        this.type = type;
        this.floor = floor;
    }

    public double getPricePerNight() {
        return type.getPricePerNight();
    }

    public String getRoomNumber() { return roomNumber; }
    public RoomType getType()     { return type; }
    public int getFloor()         { return floor; }

    @Override
    public String toString() {
        return "Room " + roomNumber + " (" + type.getLabel() + ")";
    }
}

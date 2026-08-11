package com.codealpha.hotel;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The hotel itself: all rooms, all reservations, and the rules that connect
 * them (which rooms are free on which dates, how a booking is made, how one is
 * cancelled).
 */
public class Hotel {

    private final String hotelName;
    private final Map<String, Room> rooms = new LinkedHashMap<String, Room>();
    private final List<Reservation> reservations = new ArrayList<Reservation>();

    private int bookingCounter = 1;

    public Hotel(String hotelName) {
        this.hotelName = hotelName;
        setUpRooms();
    }

    /** Floor 1 = Standard, floor 2 = Deluxe, floor 3 = Suites. */
    private void setUpRooms() {
        for (int i = 1; i <= 6; i++) {
            addRoom(new Room("10" + i, RoomType.STANDARD, 1));
        }
        for (int i = 1; i <= 4; i++) {
            addRoom(new Room("20" + i, RoomType.DELUXE, 2));
        }
        for (int i = 1; i <= 2; i++) {
            addRoom(new Room("30" + i, RoomType.SUITE, 3));
        }
    }

    public final void addRoom(Room room) {
        rooms.put(room.getRoomNumber(), room);
    }

    public Room getRoom(String roomNumber) {
        return roomNumber == null ? null : rooms.get(roomNumber.trim());
    }

    public List<Room> getAllRooms() {
        return new ArrayList<Room>(rooms.values());
    }

    /**
     * Core availability check. A room is free for the requested dates unless an
     * ACTIVE reservation for that same room overlaps the range.
     */
    public boolean isRoomAvailable(Room room, LocalDate checkIn, LocalDate checkOut) {
        for (Reservation reservation : reservations) {
            if (reservation.isActive()
                    && reservation.getRoom().getRoomNumber().equals(room.getRoomNumber())
                    && reservation.overlapsWith(checkIn, checkOut)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Finds every free room for the given dates.
     * @param type pass null to search across all categories.
     */
    public List<Room> searchAvailableRooms(RoomType type, LocalDate checkIn, LocalDate checkOut) {
        List<Room> available = new ArrayList<Room>();
        for (Room room : rooms.values()) {
            boolean typeMatches = (type == null) || room.getType() == type;
            if (typeMatches && isRoomAvailable(room, checkIn, checkOut)) {
                available.add(room);
            }
        }
        return available;
    }

    /**
     * Validates the request, takes payment, and only then confirms the booking.
     * If the payment is declined the reservation is never stored.
     */
    public Reservation bookRoom(String guestName, String guestPhone, Room room,
                                LocalDate checkIn, LocalDate checkOut, int guests,
                                String paymentMethod, String cardNumber) throws BookingException {

        if (room == null) {
            throw new BookingException("That room does not exist.");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new BookingException("Check-out must be at least one day after check-in.");
        }
        if (checkIn.isBefore(LocalDate.now())) {
            throw new BookingException("Check-in date cannot be in the past.");
        }
        if (guests > room.getType().getMaxOccupancy()) {
            throw new BookingException("A " + room.getType().getLabel()
                    + " room holds a maximum of " + room.getType().getMaxOccupancy() + " guest(s).");
        }
        if (!isRoomAvailable(room, checkIn, checkOut)) {
            throw new BookingException("Room " + room.getRoomNumber()
                    + " is already booked for those dates.");
        }

        String bookingId = generateBookingId();
        Reservation reservation = new Reservation(bookingId, guestName, guestPhone,
                room, checkIn, checkOut, guests);

        Payment payment = Payment.process(reservation.getTotalAmount(), paymentMethod, cardNumber);
        if (!payment.isSuccessful()) {
            throw new BookingException("Payment declined (transaction " + payment.getTransactionId()
                    + "). Check the card number and try again. Nothing has been charged.");
        }

        reservation.setPayment(payment);
        reservations.add(reservation);
        return reservation;
    }

    public Reservation findReservation(String bookingId) {
        if (bookingId == null) {
            return null;
        }
        for (Reservation reservation : reservations) {
            if (reservation.getBookingId().equalsIgnoreCase(bookingId.trim())) {
                return reservation;
            }
        }
        return null;
    }

    public List<Reservation> findReservationsByGuest(String name) {
        List<Reservation> results = new ArrayList<Reservation>();
        if (name == null) {
            return results;
        }
        String needle = name.trim().toLowerCase();
        for (Reservation reservation : reservations) {
            if (reservation.getGuestName().toLowerCase().contains(needle)) {
                results.add(reservation);
            }
        }
        return results;
    }

    public void cancelReservation(String bookingId) throws BookingException {
        Reservation reservation = findReservation(bookingId);
        if (reservation == null) {
            throw new BookingException("No booking found with ID '" + bookingId + "'.");
        }
        if (!reservation.isActive()) {
            throw new BookingException("Booking " + bookingId + " has already been cancelled.");
        }
        reservation.cancel();
    }

    public List<Reservation> getAllReservations() {
        return new ArrayList<Reservation>(reservations);
    }

    public List<Reservation> getActiveReservations() {
        List<Reservation> active = new ArrayList<Reservation>();
        for (Reservation reservation : reservations) {
            if (reservation.isActive()) {
                active.add(reservation);
            }
        }
        return active;
    }

    /** Money actually earned - cancelled bookings are refunded and excluded. */
    public double getTotalRevenue() {
        double total = 0.0;
        for (Reservation reservation : reservations) {
            if (reservation.isActive()) {
                total += reservation.getTotalAmount();
            }
        }
        return total;
    }

    private String generateBookingId() {
        return String.format("BK%04d", bookingCounter++);
    }

    /** Used by the file loader so IDs continue instead of restarting at BK0001. */
    public void restoreReservation(Reservation reservation) {
        reservations.add(reservation);
        try {
            int number = Integer.parseInt(reservation.getBookingId().substring(2));
            if (number >= bookingCounter) {
                bookingCounter = number + 1;
            }
        } catch (RuntimeException ignored) {
            // Non-standard ID, leave the counter alone.
        }
    }

    public String getHotelName() {
        return hotelName;
    }
}

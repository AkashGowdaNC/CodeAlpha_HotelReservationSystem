package com.codealpha.hotel;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * One booking: who, which room, which dates, how much, and what was paid.
 */
public class Reservation {

    public enum Status { CONFIRMED, CANCELLED }

    private final String bookingId;
    private final String guestName;
    private final String guestPhone;
    private final Room room;
    private final LocalDate checkIn;
    private final LocalDate checkOut;
    private final int guests;

    private Status status;
    private Payment payment;

    public Reservation(String bookingId, String guestName, String guestPhone, Room room,
                       LocalDate checkIn, LocalDate checkOut, int guests) {
        this.bookingId = bookingId;
        this.guestName = guestName;
        this.guestPhone = guestPhone;
        this.room = room;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.guests = guests;
        this.status = Status.CONFIRMED;
    }

    /** Nights, not days: checking in on the 1st and out on the 4th is 3 nights. */
    public long getNights() {
        return ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    public double getTotalAmount() {
        return getNights() * room.getPricePerNight();
    }

    /**
     * Two date ranges clash if one starts before the other ends AND ends after
     * the other starts. Someone checking out on the 5th and someone checking in
     * on the 5th do NOT clash - the room is turned over the same day.
     */
    public boolean overlapsWith(LocalDate otherCheckIn, LocalDate otherCheckOut) {
        return checkIn.isBefore(otherCheckOut) && checkOut.isAfter(otherCheckIn);
    }

    public boolean isActive() {
        return status == Status.CONFIRMED;
    }

    public void cancel() {
        this.status = Status.CANCELLED;
        if (payment != null && payment.isSuccessful()) {
            payment.markRefunded();
        }
    }

    public String getBookingId()  { return bookingId; }
    public String getGuestName()  { return guestName; }
    public String getGuestPhone() { return guestPhone; }
    public Room getRoom()         { return room; }
    public LocalDate getCheckIn() { return checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public int getGuests()        { return guests; }
    public Status getStatus()     { return status; }
    public Payment getPayment()   { return payment; }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    public void restoreStatus(Status status) {
        this.status = status;
    }
}

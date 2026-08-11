package com.codealpha.hotel;

/** Thrown when a booking or cancellation cannot go through. */
public class BookingException extends Exception {

    private static final long serialVersionUID = 1L;

    public BookingException(String message) {
        super(message);
    }
}

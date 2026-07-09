package com.one4adarsh.flightbooking.exception;

/**
 * Raised when a booking cannot acquire the flight's reservation lock within the configured timeout.
 * This is a transient condition and clients may retry with backoff. Maps to HTTP 429 with code
 * {@code FLIGHT_BUSY}.
 */
public class FlightBusyException extends FlightBookingException {

    public static final String CODE = "FLIGHT_BUSY";

    public FlightBusyException(String flightNumber) {
        super(CODE, "Flight " + flightNumber + " is handling too many concurrent bookings, please retry");
    }
}

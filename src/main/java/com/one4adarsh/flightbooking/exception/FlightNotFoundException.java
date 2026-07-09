package com.one4adarsh.flightbooking.exception;

/**
 * Raised when booking against a flight number that is not registered. Maps to HTTP 404 with code
 * {@code FLIGHT_NOT_FOUND}.
 */
public class FlightNotFoundException extends FlightBookingException {

    public static final String CODE = "FLIGHT_NOT_FOUND";

    public FlightNotFoundException(String flightNumber) {
        super(CODE, "Flight " + flightNumber + " is not registered");
    }
}

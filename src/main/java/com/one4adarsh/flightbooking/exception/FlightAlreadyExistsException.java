package com.one4adarsh.flightbooking.exception;

/**
 * Raised when registering a flight whose number is already registered. Maps to HTTP 409 with code
 * {@code FLIGHT_EXISTS}.
 */
public class FlightAlreadyExistsException extends FlightBookingException {

    public static final String CODE = "FLIGHT_EXISTS";

    public FlightAlreadyExistsException(String flightNumber) {
        super(CODE, "Flight " + flightNumber + " is already registered");
    }
}

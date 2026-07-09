package com.one4adarsh.flightbooking.exception;

/**
 * Raised when booking a flight that has no seats left. This is a permanent condition for the flight
 * and clients should not retry. Maps to HTTP 409 with code {@code SOLD_OUT}.
 */
public class FlightSoldOutException extends FlightBookingException {

    public static final String CODE = "SOLD_OUT";

    public FlightSoldOutException(String flightNumber) {
        super(CODE, "Flight " + flightNumber + " is sold out");
    }
}

package com.one4adarsh.flightbooking.exception;

/**
 * Base type for domain errors that map to a specific HTTP response.
 *
 * <p>Each subclass carries a stable, machine-readable {@code code} that the centralized exception
 * handler surfaces in the RFC 9457 Problem Details body.
 */
public abstract class FlightBookingException extends RuntimeException {

    private final String code;

    protected FlightBookingException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}

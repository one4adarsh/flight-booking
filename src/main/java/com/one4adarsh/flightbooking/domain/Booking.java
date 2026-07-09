package com.one4adarsh.flightbooking.domain;

import java.util.UUID;

/**
 * A confirmed seat booking for a single passenger on a flight.
 */
public record Booking(String bookingId, String flightNumber, String passengerName) {

    /**
     * Creates a booking with a freshly generated identifier.
     */
    public static Booking create(String flightNumber, String passengerName) {
        return new Booking(UUID.randomUUID().toString(), flightNumber, passengerName);
    }
}

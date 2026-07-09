package com.one4adarsh.flightbooking.service;

/**
 * A {@link BookingLatencySimulator} that does nothing. Intended for tests that need
 * {@link FlightBookingService} to run fast and deterministically, isolated from real timing
 * concerns (e.g. the large-scale no-overbooking invariant test).
 */
public final class NoOpBookingLatencySimulator implements BookingLatencySimulator {

    @Override
    public void simulate(String flightNumber) {
        // intentionally does nothing
    }
}

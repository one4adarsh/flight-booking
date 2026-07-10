package com.one4adarsh.flightbooking.service;

/**
 * Simulates the real-world latency of a seat reservation (e.g. a downstream inventory/payment
 * call) so that lock contention on a busy flight is genuinely observable rather than theoretical.
 *
 * <p>Invoked by {@link FlightBookingService#book} immediately after acquiring the per-flight lock
 * and before the seat is actually reserved. Never invoked from {@code registerFlight}.
 */
public interface BookingLatencySimulator {

    /**
     * Simulates reservation latency for the given flight, blocking the calling thread for as long
     * as the implementation deems appropriate.
     *
     * @param flightNumber the normalized flight number the booking is being made against
     */
    void simulate(String flightNumber);
}

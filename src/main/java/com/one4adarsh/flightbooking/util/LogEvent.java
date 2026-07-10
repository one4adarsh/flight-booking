package com.one4adarsh.flightbooking.util;

/**
 * The fixed, enumerated set of structured log event names emitted across the application.
 *
 * <p>Every structured log entry carries an {@code event} key-value pair whose value is one of
 * these names, giving a single source of truth for what events exist and making log lines
 * greppable/queryable by event type once serialized as JSON.
 */
public enum LogEvent {
    REQUEST_START,
    REQUEST_END,
    BOOKING_ATTEMPT,
    BOOKING_CONFIRMED,
    BOOKING_REJECTED,
    RESERVATION_DELAY_SIMULATED,
    FLIGHT_REGISTERED,
    FLIGHT_REGISTRATION_REJECTED,
    VALIDATION_FAILED,
    UNHANDLED_EXCEPTION
}

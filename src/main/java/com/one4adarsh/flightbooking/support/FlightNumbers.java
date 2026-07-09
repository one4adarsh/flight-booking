package com.one4adarsh.flightbooking.support;

/**
 * Normalizes flight numbers so that values differing only in case or surrounding whitespace refer
 * to the same flight (e.g. {@code " aa100 "} and {@code "AA100"}).
 */
public final class FlightNumbers {

    private FlightNumbers() {
    }

    /**
     * @return the trimmed, upper-cased flight number, or {@code null} if the input is {@code null}
     */
    public static String normalize(String flightNumber) {
        if (flightNumber == null) {
            return null;
        }
        return flightNumber.trim().toUpperCase();
    }
}

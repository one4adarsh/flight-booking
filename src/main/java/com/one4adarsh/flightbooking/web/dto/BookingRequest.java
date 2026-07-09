package com.one4adarsh.flightbooking.web.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Request body for booking a single seat on a flight.
 */
public record BookingRequest(
        @NotBlank String flightNumber,
        @NotBlank String passengerName) {
}

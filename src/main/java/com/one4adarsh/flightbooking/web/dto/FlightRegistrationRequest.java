package com.one4adarsh.flightbooking.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Request body for registering a flight.
 */
public record FlightRegistrationRequest(
        @NotBlank String flightNumber,
        @NotNull @Positive Integer capacity) {
}

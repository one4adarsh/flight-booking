package com.one4adarsh.flightbooking.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Request body for registering a flight.
 */
public record FlightRegistrationRequest(
        @Schema(description = "Unique flight number", example = "AA100")
        @NotBlank String flightNumber,
        @Schema(description = "Total seat capacity", example = "180")
        @NotNull @Positive Integer capacity) {
}

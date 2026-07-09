package com.one4adarsh.flightbooking.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * Request body for booking a single seat on a flight.
 */
public record BookingRequest(
        @Schema(description = "Flight number to book on", example = "AA100")
        @NotBlank String flightNumber,
        @Schema(description = "Name of the passenger", example = "Ada Lovelace")
        @NotBlank String passengerName) {
}

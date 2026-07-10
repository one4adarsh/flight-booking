package com.one4adarsh.flightbooking.controller;

import com.one4adarsh.flightbooking.service.FlightBookingService;
import com.one4adarsh.flightbooking.dto.FlightRegistrationRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/flights")
@Tag(name = "Flights", description = "Register flights and their seat capacity")
public class FlightController {

    private final FlightBookingService flightBookingService;

    public FlightController(FlightBookingService flightBookingService) {
        this.flightBookingService = flightBookingService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a flight", description = "Creates a flight with a fixed seat capacity.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Flight registered"),
        @ApiResponse(responseCode = "400", description = "Validation failed", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "409", description = "Flight already exists", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    public void register(@Valid @RequestBody FlightRegistrationRequest request) {
        flightBookingService.registerFlight(request.flightNumber(), request.capacity());
    }
}

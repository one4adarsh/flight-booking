package com.one4adarsh.flightbooking.web;

import com.one4adarsh.flightbooking.domain.Booking;
import com.one4adarsh.flightbooking.service.FlightBookingService;
import com.one4adarsh.flightbooking.web.dto.BookingRequest;
import com.one4adarsh.flightbooking.web.dto.BookingResponse;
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
@RequestMapping("/bookings")
@Tag(name = "Bookings", description = "Book a single seat on a registered flight")
public class BookingController {

    private final FlightBookingService flightBookingService;

    public BookingController(FlightBookingService flightBookingService) {
        this.flightBookingService = flightBookingService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Book a seat", description = "Books exactly one seat for one passenger on a registered flight.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Booking created"),
        @ApiResponse(responseCode = "400", description = "Validation failed", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "404", description = "Flight not found", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "409", description = "Flight sold out", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "429", description = "Flight temporarily busy", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    public BookingResponse book(@Valid @RequestBody BookingRequest request) {
        Booking booking = flightBookingService.book(request.flightNumber(), request.passengerName());
        return BookingResponse.from(booking);
    }
}

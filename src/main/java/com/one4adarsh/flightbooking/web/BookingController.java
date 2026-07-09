package com.one4adarsh.flightbooking.web;

import com.one4adarsh.flightbooking.domain.Booking;
import com.one4adarsh.flightbooking.service.FlightBookingService;
import com.one4adarsh.flightbooking.web.dto.BookingRequest;
import com.one4adarsh.flightbooking.web.dto.BookingResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/bookings")
public class BookingController {

    private final FlightBookingService flightBookingService;

    public BookingController(FlightBookingService flightBookingService) {
        this.flightBookingService = flightBookingService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse book(@Valid @RequestBody BookingRequest request) {
        Booking booking = flightBookingService.book(request.flightNumber(), request.passengerName());
        return BookingResponse.from(booking);
    }
}

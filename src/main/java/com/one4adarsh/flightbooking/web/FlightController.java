package com.one4adarsh.flightbooking.web;

import com.one4adarsh.flightbooking.service.FlightBookingService;
import com.one4adarsh.flightbooking.web.dto.FlightRegistrationRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/flights")
public class FlightController {

    private final FlightBookingService flightBookingService;

    public FlightController(FlightBookingService flightBookingService) {
        this.flightBookingService = flightBookingService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void register(@Valid @RequestBody FlightRegistrationRequest request) {
        flightBookingService.registerFlight(request.flightNumber(), request.capacity());
    }
}

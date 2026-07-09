package com.one4adarsh.flightbooking.web.dto;

import com.one4adarsh.flightbooking.domain.Booking;

/**
 * Response body returned when a booking is created.
 */
public record BookingResponse(String bookingId, String flightNumber, String passengerName) {

    public static BookingResponse from(Booking booking) {
        return new BookingResponse(booking.bookingId(), booking.flightNumber(), booking.passengerName());
    }
}

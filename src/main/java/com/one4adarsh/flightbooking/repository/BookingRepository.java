package com.one4adarsh.flightbooking.repository;

import com.one4adarsh.flightbooking.domain.Booking;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.springframework.stereotype.Repository;

/**
 * In-memory store of confirmed bookings keyed by booking identifier.
 */
@Repository
public class BookingRepository {

    private final ConcurrentMap<String, Booking> bookings = new ConcurrentHashMap<>();

    public void save(Booking booking) {
        bookings.put(booking.bookingId(), booking);
    }

    public int count() {
        return bookings.size();
    }
}

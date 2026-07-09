package com.one4adarsh.flightbooking.service;

import com.one4adarsh.flightbooking.domain.Booking;
import com.one4adarsh.flightbooking.domain.Flight;
import com.one4adarsh.flightbooking.exception.FlightAlreadyExistsException;
import com.one4adarsh.flightbooking.exception.FlightBusyException;
import com.one4adarsh.flightbooking.exception.FlightNotFoundException;
import com.one4adarsh.flightbooking.exception.FlightSoldOutException;
import com.one4adarsh.flightbooking.repository.BookingRepository;
import com.one4adarsh.flightbooking.repository.FlightRepository;
import com.one4adarsh.flightbooking.support.FlightNumbers;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Registers flights and books seats while guaranteeing that a flight is never overbooked.
 *
 * <p>Seat reservation is serialized per flight by a dedicated {@link ReentrantLock}. Different
 * flights never contend with each other. Acquisition is bounded by {@code lockTimeoutMillis}: if a
 * request cannot take the lock in time it is rejected as transiently busy rather than waiting
 * indefinitely, which keeps a hot flight from starving the servlet thread pool. The sold-out
 * condition (permanent) is thereby kept distinct from the busy condition (transient).
 */
@Service
public class FlightBookingService {

    private final FlightRepository flightRepository;
    private final BookingRepository bookingRepository;
    private final ConcurrentMap<String, ReentrantLock> flightLocks = new ConcurrentHashMap<>();
    private final long lockTimeoutMillis;

    public FlightBookingService(
            FlightRepository flightRepository,
            BookingRepository bookingRepository,
            @Value("${booking.lock-timeout-ms:200}") long lockTimeoutMillis) {
        this.flightRepository = flightRepository;
        this.bookingRepository = bookingRepository;
        this.lockTimeoutMillis = lockTimeoutMillis;
    }

    /**
     * Registers a flight with a fixed capacity and available seats equal to that capacity.
     *
     * @throws FlightAlreadyExistsException if a flight with the same normalized number already exists
     */
    public Flight registerFlight(String flightNumber, int capacity) {
        String normalized = FlightNumbers.normalize(flightNumber);
        Flight flight = new Flight(normalized, capacity);
        if (!flightRepository.saveIfAbsent(flight)) {
            throw new FlightAlreadyExistsException(normalized);
        }
        return flight;
    }

    /**
     * Books a single seat for one passenger on a registered flight.
     *
     * @throws FlightNotFoundException if the flight is not registered
     * @throws FlightSoldOutException if the flight has no seats left
     * @throws FlightBusyException if the flight's reservation lock cannot be acquired in time
     */
    public Booking book(String flightNumber, String passengerName) {
        String normalized = FlightNumbers.normalize(flightNumber);
        Flight flight = flightRepository.findByFlightNumber(normalized)
                .orElseThrow(() -> new FlightNotFoundException(normalized));

        ReentrantLock lock = flightLocks.computeIfAbsent(normalized, key -> new ReentrantLock());
        boolean acquired = false;
        try {
            acquired = lock.tryLock(lockTimeoutMillis, TimeUnit.MILLISECONDS);
            if (!acquired) {
                throw new FlightBusyException(normalized);
            }
            if (!flight.reserveOneSeat()) {
                throw new FlightSoldOutException(normalized);
            }
            Booking booking = Booking.create(normalized, passengerName);
            bookingRepository.save(booking);
            return booking;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new FlightBusyException(normalized);
        } finally {
            if (acquired) {
                lock.unlock();
            }
        }
    }
}

package com.one4adarsh.flightbooking.service;

import com.one4adarsh.flightbooking.domain.Booking;
import com.one4adarsh.flightbooking.domain.Flight;
import com.one4adarsh.flightbooking.exception.FlightAlreadyExistsException;
import com.one4adarsh.flightbooking.exception.FlightBusyException;
import com.one4adarsh.flightbooking.exception.FlightNotFoundException;
import com.one4adarsh.flightbooking.exception.FlightSoldOutException;
import com.one4adarsh.flightbooking.util.LogEvent;
import com.one4adarsh.flightbooking.repository.BookingRepository;
import com.one4adarsh.flightbooking.repository.FlightRepository;
import com.one4adarsh.flightbooking.util.FlightNumbers;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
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

    private static final Logger log = LoggerFactory.getLogger(FlightBookingService.class);
    private static final String FLIGHT_NUMBER = "flightNumber";

    private final FlightRepository flightRepository;
    private final BookingRepository bookingRepository;
    private final BookingLatencySimulator bookingLatencySimulator;
    private final ConcurrentMap<String, ReentrantLock> flightLocks = new ConcurrentHashMap<>();
    private final long lockTimeoutMillis;

    public FlightBookingService(
            FlightRepository flightRepository,
            BookingRepository bookingRepository,
            BookingLatencySimulator bookingLatencySimulator,
            @Value("${booking.lock-timeout-ms:750}") long lockTimeoutMillis) {
        this.flightRepository = flightRepository;
        this.bookingRepository = bookingRepository;
        this.bookingLatencySimulator = bookingLatencySimulator;
        this.lockTimeoutMillis = lockTimeoutMillis;
    }

    /**
     * Registers a flight with a fixed capacity and available seats equal to that capacity.
     *
     * @throws FlightAlreadyExistsException if a flight with the same normalized number already exists
     */
    public Flight registerFlight(String flightNumber, int capacity) {
        String normalized = FlightNumbers.normalize(flightNumber);
        MDC.put(FLIGHT_NUMBER, normalized);
        try {
            Flight flight = new Flight(normalized, capacity);
            if (!flightRepository.saveIfAbsent(flight)) {
                log.atWarn()
                        .addKeyValue("event", LogEvent.FLIGHT_REGISTRATION_REJECTED)
                        .log("Flight registration rejected: flight {} already exists", normalized);
                throw new FlightAlreadyExistsException(normalized);
            }
            log.atInfo()
                    .addKeyValue("event", LogEvent.FLIGHT_REGISTERED)
                    .log("Flight {} registered with capacity {}", normalized, capacity);
            return flight;
        } finally {
            MDC.remove(FLIGHT_NUMBER);
        }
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
        MDC.put(FLIGHT_NUMBER, normalized);
        try {
            log.atInfo()
                    .addKeyValue("event", LogEvent.BOOKING_ATTEMPT)
                    .log("Booking attempt received for flight {}", normalized);
            Flight flight = flightRepository.findByFlightNumber(normalized)
                    .orElseThrow(() -> {
                        log.atWarn()
                                .addKeyValue("event", LogEvent.BOOKING_REJECTED)
                                .log("Booking rejected: flight {} is not registered", normalized);
                        return new FlightNotFoundException(normalized);
                    });

            ReentrantLock lock = flightLocks.computeIfAbsent(normalized, key -> new ReentrantLock());
            boolean acquired = false;
            try {
                acquired = lock.tryLock(lockTimeoutMillis, TimeUnit.MILLISECONDS);
                if (!acquired) {
                    log.atWarn()
                            .addKeyValue("event", LogEvent.BOOKING_REJECTED)
                            .log(
                                    "Booking rejected: flight {} is busy (lock not acquired within {} ms)",
                                    normalized,
                                    lockTimeoutMillis);
                    throw new FlightBusyException(normalized);
                }
                bookingLatencySimulator.simulate(normalized);
                if (!flight.reserveOneSeat()) {
                    log.atWarn()
                            .addKeyValue("event", LogEvent.BOOKING_REJECTED)
                            .log("Booking rejected: flight {} is sold out", normalized);
                    throw new FlightSoldOutException(normalized);
                }
                Booking booking = Booking.create(normalized, passengerName);
                bookingRepository.save(booking);
                log.atInfo()
                        .addKeyValue("event", LogEvent.BOOKING_CONFIRMED)
                        .log(
                                "Booking {} confirmed for flight {}, {} seats remaining",
                                booking.bookingId(),
                                normalized,
                                flight.getAvailableSeats());
                return booking;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.atWarn()
                        .addKeyValue("event", LogEvent.BOOKING_REJECTED)
                        .log("Booking rejected: interrupted while acquiring lock for flight {}", normalized);
                throw new FlightBusyException(normalized);
            } finally {
                if (acquired) {
                    lock.unlock();
                }
            }
        } finally {
            MDC.remove(FLIGHT_NUMBER);
        }
    }
}

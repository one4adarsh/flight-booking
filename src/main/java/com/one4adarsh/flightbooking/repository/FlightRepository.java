package com.one4adarsh.flightbooking.repository;

import com.one4adarsh.flightbooking.domain.Flight;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.springframework.stereotype.Repository;

/**
 * In-memory store of registered flights keyed by normalized flight number.
 */
@Repository
public class FlightRepository {

    private final ConcurrentMap<String, Flight> flights = new ConcurrentHashMap<>();

    /**
     * Stores the flight only if its flight number is not already registered.
     *
     * @return {@code true} if the flight was stored, {@code false} if one was already registered
     */
    public boolean saveIfAbsent(Flight flight) {
        return flights.putIfAbsent(flight.getFlightNumber(), flight) == null;
    }

    public Optional<Flight> findByFlightNumber(String flightNumber) {
        return Optional.ofNullable(flights.get(flightNumber));
    }
}

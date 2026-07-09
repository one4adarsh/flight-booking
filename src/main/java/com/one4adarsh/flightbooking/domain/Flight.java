package com.one4adarsh.flightbooking.domain;

/**
 * A registered flight and its seat inventory.
 *
 * <p>Instances are mutable in {@code availableSeats} only. All mutation is expected to happen while
 * the caller holds the flight's reservation lock, so the methods here are deliberately free of any
 * internal synchronization.
 */
public class Flight {

    private final String flightNumber;
    private final int capacity;
    private int availableSeats;

    public Flight(String flightNumber, int capacity) {
        this.flightNumber = flightNumber;
        this.capacity = capacity;
        this.availableSeats = capacity;
    }

    /**
     * Reserves a single seat if one is available.
     *
     * <p>The check and decrement are performed together so that, under the flight's reservation
     * lock, a flight can never be booked beyond its capacity.
     *
     * @return {@code true} if a seat was reserved, {@code false} if the flight was already full
     */
    public boolean reserveOneSeat() {
        if (availableSeats <= 0) {
            return false;
        }
        availableSeats--;
        return true;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getAvailableSeats() {
        return availableSeats;
    }
}

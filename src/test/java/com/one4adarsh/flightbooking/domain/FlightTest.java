package com.one4adarsh.flightbooking.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class FlightTest {

    @Test
    void newFlightStartsWithAvailableSeatsEqualToCapacity() {
        Flight flight = new Flight("AA100", 3);

        assertThat(flight.getCapacity()).isEqualTo(3);
        assertThat(flight.getAvailableSeats()).isEqualTo(3);
    }

    @Test
    void reserveOneSeatDecrementsWhileSeatsRemain() {
        Flight flight = new Flight("AA100", 2);

        assertThat(flight.reserveOneSeat()).isTrue();
        assertThat(flight.getAvailableSeats()).isEqualTo(1);

        assertThat(flight.reserveOneSeat()).isTrue();
        assertThat(flight.getAvailableSeats()).isZero();
    }

    @Test
    void reserveOneSeatReturnsFalseAndDoesNotGoNegativeWhenFull() {
        Flight flight = new Flight("AA100", 1);
        flight.reserveOneSeat();

        assertThat(flight.reserveOneSeat()).isFalse();
        assertThat(flight.getAvailableSeats()).isZero();
    }

    @Test
    void zeroCapacityFlightCannotBeBooked() {
        Flight flight = new Flight("AA100", 0);

        assertThat(flight.reserveOneSeat()).isFalse();
        assertThat(flight.getAvailableSeats()).isZero();
    }
}

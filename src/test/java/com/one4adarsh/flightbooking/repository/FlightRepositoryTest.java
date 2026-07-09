package com.one4adarsh.flightbooking.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.one4adarsh.flightbooking.domain.Flight;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FlightRepositoryTest {

    private FlightRepository repository;

    @BeforeEach
    void setUp() {
        repository = new FlightRepository();
    }

    @Test
    void saveIfAbsentStoresANewFlight() {
        boolean stored = repository.saveIfAbsent(new Flight("AA100", 5));

        assertThat(stored).isTrue();
        assertThat(repository.findByFlightNumber("AA100")).isPresent();
    }

    @Test
    void saveIfAbsentRejectsADuplicateKey() {
        repository.saveIfAbsent(new Flight("AA100", 5));

        boolean storedAgain = repository.saveIfAbsent(new Flight("AA100", 9));

        assertThat(storedAgain).isFalse();
        assertThat(repository.findByFlightNumber("AA100"))
                .get()
                .extracting(Flight::getCapacity)
                .isEqualTo(5);
    }

    @Test
    void findByFlightNumberReturnsEmptyForUnknownFlight() {
        assertThat(repository.findByFlightNumber("ZZ999")).isEmpty();
    }
}

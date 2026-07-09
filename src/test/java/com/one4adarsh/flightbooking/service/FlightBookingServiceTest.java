package com.one4adarsh.flightbooking.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.mock;

import com.one4adarsh.flightbooking.domain.Booking;
import com.one4adarsh.flightbooking.domain.Flight;
import com.one4adarsh.flightbooking.exception.FlightAlreadyExistsException;
import com.one4adarsh.flightbooking.exception.FlightNotFoundException;
import com.one4adarsh.flightbooking.exception.FlightSoldOutException;
import com.one4adarsh.flightbooking.repository.BookingRepository;
import com.one4adarsh.flightbooking.repository.FlightRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FlightBookingServiceTest {

    private FlightRepository flightRepository;
    private BookingRepository bookingRepository;
    private BookingLatencySimulator bookingLatencySimulator;
    private FlightBookingService service;

    @BeforeEach
    void setUp() {
        flightRepository = new FlightRepository();
        bookingRepository = new BookingRepository();
        bookingLatencySimulator = mock(BookingLatencySimulator.class);
        service = new FlightBookingService(
                flightRepository, bookingRepository, bookingLatencySimulator, 200);
    }

    @Test
    void registerFlightStoresFlightWithAvailableSeatsEqualToCapacity() {
        Flight flight = service.registerFlight("aa100", 5);

        assertThat(flight.getFlightNumber()).isEqualTo("AA100");
        assertThat(flight.getAvailableSeats()).isEqualTo(5);
        assertThat(flightRepository.findByFlightNumber("AA100")).isPresent();
    }

    @Test
    void registerFlightRejectsCaseInsensitiveDuplicate() {
        service.registerFlight("AA100", 5);

        assertThatExceptionOfType(FlightAlreadyExistsException.class)
                .isThrownBy(() -> service.registerFlight("  aa100 ", 3));
    }

    @Test
    void bookDecrementsSeatsAndRecordsABooking() {
        service.registerFlight("AA100", 2);

        Booking booking = service.book("aa100", "Ada");

        assertThat(booking.bookingId()).isNotBlank();
        assertThat(booking.flightNumber()).isEqualTo("AA100");
        assertThat(booking.passengerName()).isEqualTo("Ada");
        assertThat(flightRepository.findByFlightNumber("AA100").orElseThrow().getAvailableSeats())
                .isEqualTo(1);
        assertThat(bookingRepository.count()).isEqualTo(1);
    }

    @Test
    void bookUnknownFlightThrowsFlightNotFound() {
        assertThatExceptionOfType(FlightNotFoundException.class)
                .isThrownBy(() -> service.book("ZZ999", "Ada"));
    }

    @Test
    void bookSoldOutFlightThrowsFlightSoldOut() {
        service.registerFlight("AA100", 1);
        service.book("AA100", "Ada");

        assertThatExceptionOfType(FlightSoldOutException.class)
                .isThrownBy(() -> service.book("AA100", "Grace"));
        assertThat(bookingRepository.count()).isEqualTo(1);
    }

    @Test
    void registerFlightNeverInvokesTheLatencySimulator() {
        service.registerFlight("AA100", 5);

        then(bookingLatencySimulator).shouldHaveNoInteractions();
    }

    @Test
    void bookInvokesTheLatencySimulatorAfterAcquiringTheLock() {
        service.registerFlight("AA100", 2);

        service.book("AA100", "Ada");

        then(bookingLatencySimulator).should().simulate("AA100");
    }
}

package com.one4adarsh.flightbooking.exception;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class FlightExceptionsTest {

    @Test
    void flightAlreadyExistsExceptionExposesCodeAndMessage() {
        FlightAlreadyExistsException ex = new FlightAlreadyExistsException("AA100");

        assertThat(ex.getCode()).isEqualTo(FlightAlreadyExistsException.CODE).isEqualTo("FLIGHT_EXISTS");
        assertThat(ex.getMessage()).contains("AA100");
    }

    @Test
    void flightNotFoundExceptionExposesCodeAndMessage() {
        FlightNotFoundException ex = new FlightNotFoundException("AA100");

        assertThat(ex.getCode()).isEqualTo(FlightNotFoundException.CODE).isEqualTo("FLIGHT_NOT_FOUND");
        assertThat(ex.getMessage()).contains("AA100");
    }

    @Test
    void flightSoldOutExceptionExposesCodeAndMessage() {
        FlightSoldOutException ex = new FlightSoldOutException("AA100");

        assertThat(ex.getCode()).isEqualTo(FlightSoldOutException.CODE).isEqualTo("SOLD_OUT");
        assertThat(ex.getMessage()).contains("AA100");
    }

    @Test
    void flightBusyExceptionExposesCodeAndMessage() {
        FlightBusyException ex = new FlightBusyException("AA100");

        assertThat(ex.getCode()).isEqualTo(FlightBusyException.CODE).isEqualTo("FLIGHT_BUSY");
        assertThat(ex.getMessage()).contains("AA100");
    }

    @Test
    void domainExceptionsShareTheCommonBaseType() {
        assertThat(new FlightSoldOutException("AA100")).isInstanceOf(FlightBookingException.class);
    }
}

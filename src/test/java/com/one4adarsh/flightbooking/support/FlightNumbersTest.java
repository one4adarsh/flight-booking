package com.one4adarsh.flightbooking.support;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FlightNumbersTest {

    @ParameterizedTest
    @CsvSource({
        "aa100, AA100",
        "'  aa100  ', AA100",
        "AA100, AA100",
        "aA100, AA100"
    })
    void normalizeTrimsAndUppercases(String input, String expected) {
        assertThat(FlightNumbers.normalize(input)).isEqualTo(expected);
    }

    @Test
    void normalizeIsNullSafe() {
        assertThat(FlightNumbers.normalize(null)).isNull();
    }
}

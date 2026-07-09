package com.one4adarsh.flightbooking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class FlightBookingEndToEndTest {

    @LocalServerPort
    private int port;

    private final RestClient client = RestClient.create();

    @Test
    void registerThenBookUntilFullThenRejectWithSoldOut() {
        int capacity = 2;
        ResponseEntity<Void> registration = client.post()
                .uri(url("/flights"))
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("flightNumber", "AA100", "capacity", capacity))
                .retrieve()
                .toBodilessEntity();
        assertThat(registration.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        for (int seat = 1; seat <= capacity; seat++) {
            ResponseEntity<Map> booking = client.post()
                    .uri(url("/bookings"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("flightNumber", "AA100", "passengerName", "Passenger " + seat))
                    .retrieve()
                    .toEntity(Map.class);
            assertThat(booking.getStatusCode()).isEqualTo(HttpStatus.CREATED);
            assertThat(booking.getBody()).containsKey("bookingId");
            assertThat(booking.getBody().get("flightNumber")).isEqualTo("AA100");
        }

        try {
            client.post()
                    .uri(url("/bookings"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("flightNumber", "AA100", "passengerName", "One Too Many"))
                    .retrieve()
                    .toBodilessEntity();
            fail("Expected the sold-out flight to reject the booking with 409");
        } catch (HttpClientErrorException ex) {
            assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
            assertThat(ex.getResponseBodyAsString()).contains("SOLD_OUT");
        }
    }

    private String url(String path) {
        return "http://localhost:" + port + path;
    }
}

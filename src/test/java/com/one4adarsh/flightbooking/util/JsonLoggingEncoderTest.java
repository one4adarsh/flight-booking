package com.one4adarsh.flightbooking.util;

import static org.assertj.core.api.Assertions.assertThat;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.spi.LoggingEvent;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.util.List;
import net.logstash.logback.encoder.LogstashEncoder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.slf4j.event.KeyValuePair;

/**
 * Verifies that the configured JSON encoder produces valid, parseable JSON with the expected
 * fields, independent of Spring Boot wiring.
 */
class JsonLoggingEncoderTest {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private LogstashEncoder encoder;

    @BeforeEach
    void setUp() {
        encoder = new LogstashEncoder();
        encoder.start();
    }

    @AfterEach
    void tearDown() {
        encoder.stop();
        MDC.clear();
    }

    @Test
    void encodesLogLineAsValidJsonWithExpectedFields() throws Exception {
        MDC.put("correlationId", "test-correlation-id");
        MDC.put("flightNumber", "AA100");

        LoggingEvent event = new LoggingEvent();
        event.setLoggerName("com.one4adarsh.flightbooking.service.FlightBookingService");
        event.setLevel(Level.INFO);
        event.setMessage("Flight {} registered with capacity {}");
        event.setArgumentArray(new Object[] {"AA100", 42});
        event.setKeyValuePairs(List.of(new KeyValuePair("event", LogEvent.FLIGHT_REGISTERED)));
        event.setMDCPropertyMap(MDC.getCopyOfContextMap());
        event.setTimeStamp(System.currentTimeMillis());

        String json = new String(encoder.encode(event), StandardCharsets.UTF_8).trim();

        JsonNode node = objectMapper.readTree(json);
        assertThat(node.get("message").asText()).isEqualTo("Flight AA100 registered with capacity 42");
        assertThat(node.get("level").asText()).isEqualTo("INFO");
        assertThat(node.get("event").asText()).isEqualTo("FLIGHT_REGISTERED");
        assertThat(node.get("correlationId").asText()).isEqualTo("test-correlation-id");
        assertThat(node.get("flightNumber").asText()).isEqualTo("AA100");
    }
}

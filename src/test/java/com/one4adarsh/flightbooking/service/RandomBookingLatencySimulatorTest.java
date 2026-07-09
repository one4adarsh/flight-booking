package com.one4adarsh.flightbooking.service;

import static org.assertj.core.api.Assertions.assertThat;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.one4adarsh.flightbooking.util.LogEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

class RandomBookingLatencySimulatorTest {

    private static final long MIN_DELAY_MS = 500;
    private static final long MAX_DELAY_MS = 1000;

    private RandomBookingLatencySimulator simulator;
    private Logger simulatorLogger;
    private ListAppender<ILoggingEvent> appender;

    @BeforeEach
    void setUp() {
        simulator = new RandomBookingLatencySimulator(MIN_DELAY_MS, MAX_DELAY_MS);
        simulatorLogger = (Logger) LoggerFactory.getLogger(RandomBookingLatencySimulator.class);
        appender = new ListAppender<>();
        appender.start();
        simulatorLogger.addAppender(appender);
    }

    @AfterEach
    void tearDown() {
        simulatorLogger.detachAppender(appender);
    }

    private static boolean hasKeyValue(ILoggingEvent event, String key, Object expectedValue) {
        return event.getKeyValuePairs() != null
                && event.getKeyValuePairs().stream()
                        .anyMatch(pair -> key.equals(pair.key) && expectedValue.equals(pair.value));
    }

    @Test
    void sampledDelaysAlwaysFallWithinConfiguredRangeAndAreLogged() {
        int samples = 6;
        for (int i = 0; i < samples; i++) {
            long start = System.nanoTime();
            simulator.simulate("AA100");
            long elapsedMs = (System.nanoTime() - start) / 1_000_000;

            // Allow small scheduling slack below the configured minimum.
            assertThat(elapsedMs).isGreaterThanOrEqualTo(MIN_DELAY_MS - 20);
            assertThat(elapsedMs).isLessThanOrEqualTo(MAX_DELAY_MS + 200);
        }

        assertThat(appender.list).hasSize(samples);
        assertThat(appender.list)
                .allSatisfy(event -> {
                    assertThat(event.getLevel()).isEqualTo(Level.INFO);
                    assertThat(hasKeyValue(event, "event", LogEvent.RESERVATION_DELAY_SIMULATED)).isTrue();
                    Object delayMs = event.getKeyValuePairs().stream()
                            .filter(pair -> "delayMs".equals(pair.key))
                            .findFirst()
                            .orElseThrow()
                            .value;
                    assertThat((Long) delayMs).isBetween(MIN_DELAY_MS, MAX_DELAY_MS);
                });
    }
}

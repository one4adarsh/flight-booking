package com.one4adarsh.flightbooking.service;

import com.one4adarsh.flightbooking.util.LogEvent;
import java.util.concurrent.ThreadLocalRandom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Production {@link BookingLatencySimulator}: sleeps a random duration uniformly distributed
 * between {@code booking.reservation-delay-min-ms} and {@code booking.reservation-delay-max-ms}
 * to model the real-world latency of a downstream reservation call, then logs
 * {@link LogEvent#RESERVATION_DELAY_SIMULATED} with the sampled delay.
 *
 * <p>This is genuine production behavior, not demo/profile-gated: every {@code book()} call incurs
 * it, which is what makes the bounded-contention (busy vs. success) behavior demonstrable under
 * real timing rather than theoretical.
 */
@Component
public class RandomBookingLatencySimulator implements BookingLatencySimulator {

    private static final Logger log = LoggerFactory.getLogger(RandomBookingLatencySimulator.class);

    private final long minDelayMillis;
    private final long maxDelayMillis;

    public RandomBookingLatencySimulator(
            @Value("${booking.reservation-delay-min-ms:500}") long minDelayMillis,
            @Value("${booking.reservation-delay-max-ms:1000}") long maxDelayMillis) {
        this.minDelayMillis = minDelayMillis;
        this.maxDelayMillis = maxDelayMillis;
    }

    @Override
    public void simulate(String flightNumber) {
        long delayMillis = ThreadLocalRandom.current().nextLong(minDelayMillis, maxDelayMillis + 1);
        try {
            Thread.sleep(delayMillis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }
        log.atInfo()
                .addKeyValue("event", LogEvent.RESERVATION_DELAY_SIMULATED)
                .addKeyValue("delayMs", delayMillis)
                .log("Simulated reservation delay of {} ms for flight {}", delayMillis, flightNumber);
    }
}

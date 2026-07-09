package com.one4adarsh.flightbooking.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import com.one4adarsh.flightbooking.exception.FlightBusyException;
import com.one4adarsh.flightbooking.exception.FlightSoldOutException;
import com.one4adarsh.flightbooking.repository.BookingRepository;
import com.one4adarsh.flightbooking.repository.FlightRepository;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;
import org.junit.jupiter.api.Test;

/**
 * Verifies the no-overbooking invariant under contention and the transient-busy rejection path.
 */
class FlightBookingServiceConcurrencyTest {

    @Test
    void concurrentBookingsNeverExceedCapacity() throws InterruptedException {
        int capacity = 100;
        int attempts = 500;
        FlightRepository flightRepository = new FlightRepository();
        BookingRepository bookingRepository = new BookingRepository();
        // Generous timeout so contention resolves to sold-out, isolating the overbooking invariant.
        FlightBookingService service =
                new FlightBookingService(
                        flightRepository, bookingRepository, new NoOpBookingLatencySimulator(), 5000);
        service.registerFlight("AA100", capacity);

        ExecutorService pool = Executors.newFixedThreadPool(32);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(attempts);
        AtomicInteger booked = new AtomicInteger();
        AtomicInteger soldOut = new AtomicInteger();

        for (int i = 0; i < attempts; i++) {
            pool.submit(() -> {
                try {
                    start.await();
                    service.book("AA100", "passenger");
                    booked.incrementAndGet();
                } catch (FlightSoldOutException e) {
                    soldOut.incrementAndGet();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            });
        }

        start.countDown();
        assertThat(done.await(30, TimeUnit.SECONDS)).isTrue();
        pool.shutdownNow();

        assertThat(booked.get()).isEqualTo(capacity);
        assertThat(soldOut.get()).isEqualTo(attempts - capacity);
        assertThat(bookingRepository.count()).isEqualTo(capacity);
        assertThat(flightRepository.findByFlightNumber("AA100").orElseThrow().getAvailableSeats())
                .isZero();
    }

    @Test
    @SuppressWarnings("unchecked")
    void bookRejectsAsBusyWhenLockCannotBeAcquiredInTime() throws Exception {
        FlightRepository flightRepository = new FlightRepository();
        BookingRepository bookingRepository = new BookingRepository();
        FlightBookingService service =
                new FlightBookingService(
                        flightRepository, bookingRepository, new NoOpBookingLatencySimulator(), 50);
        service.registerFlight("AA100", 5);

        // Pre-seed the per-flight lock so we can hold it from another thread; book() will reuse it.
        Field field = FlightBookingService.class.getDeclaredField("flightLocks");
        field.setAccessible(true);
        ConcurrentMap<String, ReentrantLock> locks =
                (ConcurrentMap<String, ReentrantLock>) field.get(service);
        ReentrantLock lock = new ReentrantLock();
        locks.put("AA100", lock);

        CountDownLatch locked = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        Thread holder = new Thread(() -> {
            lock.lock();
            try {
                locked.countDown();
                release.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                lock.unlock();
            }
        });
        holder.start();

        try {
            assertThat(locked.await(2, TimeUnit.SECONDS)).isTrue();
            assertThatExceptionOfType(FlightBusyException.class)
                    .isThrownBy(() -> service.book("AA100", "Ada"));
            assertThat(bookingRepository.count()).isZero();
        } finally {
            release.countDown();
            holder.join(2000);
        }
    }

    @Test
    void atLeastOneConcurrentBookingIsRejectedAsBusyUnderRealisticTiming() throws InterruptedException {
        int attempts = 5;
        FlightRepository flightRepository = new FlightRepository();
        BookingRepository bookingRepository = new BookingRepository();
        // Real randomized reservation delay (500-1000ms) with the production-tuned 750ms lock
        // timeout: whichever thread wins the per-flight lock holds it for its own sampled delay,
        // which is highly likely to exceed at least one other waiter's 750ms budget.
        BookingLatencySimulator realisticLatency = new RandomBookingLatencySimulator(500, 1000);
        FlightBookingService service =
                new FlightBookingService(flightRepository, bookingRepository, realisticLatency, 750);
        // Ample capacity so contention resolves to busy/success, never sold-out.
        service.registerFlight("AA100", attempts);

        ExecutorService pool = Executors.newFixedThreadPool(attempts);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(attempts);
        AtomicInteger booked = new AtomicInteger();
        AtomicInteger busy = new AtomicInteger();

        for (int i = 0; i < attempts; i++) {
            pool.submit(() -> {
                try {
                    start.await();
                    service.book("AA100", "passenger");
                    booked.incrementAndGet();
                } catch (FlightBusyException e) {
                    busy.incrementAndGet();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            });
        }

        start.countDown();
        assertThat(done.await(10, TimeUnit.SECONDS)).isTrue();
        pool.shutdownNow();

        assertThat(busy.get()).isGreaterThanOrEqualTo(1);
        assertThat(booked.get() + busy.get()).isEqualTo(attempts);
    }
}

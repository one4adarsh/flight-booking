package com.one4adarsh.flightbooking.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.one4adarsh.flightbooking.domain.Booking;
import org.junit.jupiter.api.Test;

class BookingRepositoryTest {

    @Test
    void saveStoresBookingsAndCountReflectsThem() {
        BookingRepository repository = new BookingRepository();
        assertThat(repository.count()).isZero();

        repository.save(Booking.create("AA100", "Ada"));
        repository.save(Booking.create("AA100", "Grace"));

        assertThat(repository.count()).isEqualTo(2);
    }
}

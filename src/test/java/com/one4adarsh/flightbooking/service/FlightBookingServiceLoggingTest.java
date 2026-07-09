package com.one4adarsh.flightbooking.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.one4adarsh.flightbooking.exception.FlightSoldOutException;
import com.one4adarsh.flightbooking.util.LogEvent;
import com.one4adarsh.flightbooking.repository.BookingRepository;
import com.one4adarsh.flightbooking.repository.FlightRepository;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.slf4j.event.KeyValuePair;

class FlightBookingServiceLoggingTest {

    private Logger serviceLogger;
    private ListAppender<ILoggingEvent> appender;
    private FlightBookingService service;

    @BeforeEach
    void setUp() {
        service = new FlightBookingService(
                new FlightRepository(), new BookingRepository(), new NoOpBookingLatencySimulator(), 200);
        serviceLogger = (Logger) LoggerFactory.getLogger(FlightBookingService.class);
        appender = new ListAppender<>();
        appender.start();
        serviceLogger.addAppender(appender);
    }

    @AfterEach
    void tearDown() {
        serviceLogger.detachAppender(appender);
    }

    private static boolean hasEvent(ILoggingEvent event, LogEvent expected) {
        List<KeyValuePair> pairs = event.getKeyValuePairs();
        return pairs != null
                && pairs.stream().anyMatch(pair -> "event".equals(pair.key) && expected.equals(pair.value));
    }

    @Test
    void logsBookingAttemptAndSuccess() {
        service.registerFlight("AA100", 1);

        service.book("AA100", "Ada");

        List<String> messages = appender.list.stream().map(ILoggingEvent::getFormattedMessage).toList();
        assertThat(messages).anyMatch(message -> message.contains("Booking attempt") && message.contains("AA100"));
        assertThat(messages).anyMatch(message -> message.contains("confirmed") && message.contains("AA100"));

        assertThat(appender.list).anyMatch(event -> hasEvent(event, LogEvent.BOOKING_ATTEMPT));
        assertThat(appender.list).anyMatch(event -> hasEvent(event, LogEvent.BOOKING_CONFIRMED));
    }

    @Test
    void logsBookingRejectionReason() {
        service.registerFlight("AA100", 1);
        service.book("AA100", "Ada");

        assertThatThrownBy(() -> service.book("AA100", "Bob")).isInstanceOf(FlightSoldOutException.class);

        assertThat(appender.list)
                .anyMatch(event -> event.getLevel() == Level.WARN
                        && event.getFormattedMessage().contains("sold out")
                        && event.getFormattedMessage().contains("AA100")
                        && hasEvent(event, LogEvent.BOOKING_REJECTED));
    }

    @Test
    void logsFlightRegistration() {
        service.registerFlight("AA100", 5);

        assertThat(appender.list).anyMatch(event -> hasEvent(event, LogEvent.FLIGHT_REGISTERED));
    }

    @Test
    void logsFlightRegistrationRejection() {
        service.registerFlight("AA100", 5);

        assertThatThrownBy(() -> service.registerFlight("AA100", 5)).isNotNull();

        assertThat(appender.list).anyMatch(event -> hasEvent(event, LogEvent.FLIGHT_REGISTRATION_REJECTED));
    }
}


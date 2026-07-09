package com.one4adarsh.flightbooking.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.one4adarsh.flightbooking.exception.FlightSoldOutException;
import com.one4adarsh.flightbooking.repository.BookingRepository;
import com.one4adarsh.flightbooking.repository.FlightRepository;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

class FlightBookingServiceLoggingTest {

    private Logger serviceLogger;
    private ListAppender<ILoggingEvent> appender;
    private FlightBookingService service;

    @BeforeEach
    void setUp() {
        service = new FlightBookingService(new FlightRepository(), new BookingRepository(), 200);
        serviceLogger = (Logger) LoggerFactory.getLogger(FlightBookingService.class);
        appender = new ListAppender<>();
        appender.start();
        serviceLogger.addAppender(appender);
    }

    @AfterEach
    void tearDown() {
        serviceLogger.detachAppender(appender);
    }

    @Test
    void logsBookingAttemptAndSuccess() {
        service.registerFlight("AA100", 1);

        service.book("AA100", "Ada");

        List<String> messages = appender.list.stream().map(ILoggingEvent::getFormattedMessage).toList();
        assertThat(messages).anyMatch(message -> message.contains("Booking attempt") && message.contains("AA100"));
        assertThat(messages).anyMatch(message -> message.contains("confirmed") && message.contains("AA100"));
    }

    @Test
    void logsBookingRejectionReason() {
        service.registerFlight("AA100", 1);
        service.book("AA100", "Ada");

        assertThatThrownBy(() -> service.book("AA100", "Bob")).isInstanceOf(FlightSoldOutException.class);

        assertThat(appender.list)
                .anyMatch(event -> event.getLevel() == Level.WARN
                        && event.getFormattedMessage().contains("sold out")
                        && event.getFormattedMessage().contains("AA100"));
    }
}

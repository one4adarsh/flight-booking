package com.one4adarsh.flightbooking.exception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.one4adarsh.flightbooking.controller.BookingController;
import com.one4adarsh.flightbooking.controller.FlightController;
import com.one4adarsh.flightbooking.service.FlightBookingService;
import com.one4adarsh.flightbooking.util.LogEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest({BookingController.class, FlightController.class})
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FlightBookingService flightBookingService;

    private Logger handlerLogger;
    private ListAppender<ILoggingEvent> appender;

    @BeforeEach
    void setUp() {
        handlerLogger = (Logger) org.slf4j.LoggerFactory.getLogger(GlobalExceptionHandler.class);
        appender = new ListAppender<>();
        appender.start();
        handlerLogger.addAppender(appender);
    }

    @AfterEach
    void tearDown() {
        handlerLogger.detachAppender(appender);
    }

    private static boolean hasKeyValue(ILoggingEvent event, String key, Object expectedValue) {
        return event.getKeyValuePairs() != null
                && event.getKeyValuePairs().stream()
                        .anyMatch(pair -> key.equals(pair.key) && expectedValue.equals(pair.value));
    }

    @Test
    void flightNotFoundMapsTo404() throws Exception {
        given(flightBookingService.book(anyString(), anyString()))
                .willThrow(new FlightNotFoundException("AA100"));

        mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"flightNumber\":\"AA100\",\"passengerName\":\"Ada\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("FLIGHT_NOT_FOUND"));
    }

    @Test
    void soldOutMapsTo409() throws Exception {
        given(flightBookingService.book(anyString(), anyString()))
                .willThrow(new FlightSoldOutException("AA100"));

        mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"flightNumber\":\"AA100\",\"passengerName\":\"Ada\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("SOLD_OUT"));
    }

    @Test
    void flightBusyMapsTo429() throws Exception {
        given(flightBookingService.book(anyString(), anyString()))
                .willThrow(new FlightBusyException("AA100"));

        mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"flightNumber\":\"AA100\",\"passengerName\":\"Ada\"}"))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.code").value("FLIGHT_BUSY"));
    }

    @Test
    void flightAlreadyExistsMapsTo409() throws Exception {
        given(flightBookingService.registerFlight(anyString(), anyInt()))
                .willThrow(new FlightAlreadyExistsException("AA100"));

        mockMvc.perform(post("/flights")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"flightNumber\":\"AA100\",\"capacity\":100}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("FLIGHT_EXISTS"));
    }

    @Test
    void validationFailureMapsTo400WithFieldErrors() throws Exception {
        mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"flightNumber\":\"AA100\",\"passengerName\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors").isArray())
                .andExpect(jsonPath("$.errors[0].field").value("passengerName"));

        assertThat(appender.list).anyMatch(event -> event.getLevel() == Level.WARN
                && hasKeyValue(event, "event", LogEvent.VALIDATION_FAILED)
                && hasKeyValue(event, "fields", "passengerName"));
    }

    @Test
    void unhandledExceptionMapsTo500AndIsLogged() throws Exception {
        given(flightBookingService.book(anyString(), anyString()))
                .willThrow(new IllegalStateException("boom"));

        mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"flightNumber\":\"AA100\",\"passengerName\":\"Ada\"}"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("UNEXPECTED_ERROR"));

        assertThat(appender.list).anyMatch(event -> event.getLevel() == Level.ERROR
                && hasKeyValue(event, "event", LogEvent.UNHANDLED_EXCEPTION)
                && event.getThrowableProxy() != null
                && "java.lang.IllegalStateException".equals(event.getThrowableProxy().getClassName()));
    }
}


package com.one4adarsh.flightbooking.filter;

import static org.assertj.core.api.Assertions.assertThat;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.one4adarsh.flightbooking.util.LogEvent;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class RequestLoggingFilterTest {

    private final RequestLoggingFilter filter = new RequestLoggingFilter();
    private Logger filterLogger;
    private ListAppender<ILoggingEvent> appender;

    @BeforeEach
    void setUp() {
        filterLogger = (Logger) LoggerFactory.getLogger(RequestLoggingFilter.class);
        appender = new ListAppender<>();
        appender.start();
        filterLogger.addAppender(appender);
    }

    @AfterEach
    void tearDown() {
        filterLogger.detachAppender(appender);
    }

    private static boolean hasKeyValue(ILoggingEvent event, String key, Object expectedValue) {
        return event.getKeyValuePairs() != null
                && event.getKeyValuePairs().stream()
                        .anyMatch(pair -> key.equals(pair.key) && expectedValue.equals(pair.value));
    }

    @Test
    void logsRequestStartAndEndWithExpectedFields() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/flights");
        MockHttpServletResponse response = new MockHttpServletResponse();
        response.setStatus(201);
        FilterChain chain = (req, res) -> {};

        filter.doFilter(request, response, chain);

        assertThat(appender.list).anyMatch(event -> hasEvent(event, LogEvent.REQUEST_START)
                && hasKeyValue(event, "httpMethod", "GET")
                && hasKeyValue(event, "path", "/flights"));

        assertThat(appender.list).anyMatch(event -> hasEvent(event, LogEvent.REQUEST_END)
                && hasKeyValue(event, "httpMethod", "GET")
                && hasKeyValue(event, "path", "/flights")
                && hasKeyValue(event, "status", 201)
                && event.getKeyValuePairs().stream().anyMatch(pair -> "durationMs".equals(pair.key)));
    }

    private static boolean hasEvent(ILoggingEvent event, LogEvent expected) {
        return hasKeyValue(event, "event", expected);
    }

    @Test
    void correlationIdIsPresentWhenRequestLoggingFilterRuns() throws Exception {
        CorrelationIdFilter correlationIdFilter = new CorrelationIdFilter();
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/bookings");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicReference<String> correlationIdDuringLogging = new AtomicReference<>();

        FilterChain terminalChain = (req, res) ->
                correlationIdDuringLogging.set(MDC.get("correlationId"));

        // CorrelationIdFilter (order 10) wraps RequestLoggingFilter (order 20), mirroring the
        // real filter chain ordering, proving the correlation id is available when
        // RequestLoggingFilter logs.
        correlationIdFilter.doFilter(request, response, (req, res) -> filter.doFilter(
                (HttpServletRequest) req, (HttpServletResponse) res, terminalChain));

        assertThat(correlationIdDuringLogging.get()).isNotBlank();
        assertThat(appender.list)
                .allSatisfy(event -> assertThat(event.getMDCPropertyMap().get("correlationId"))
                        .isEqualTo(correlationIdDuringLogging.get()));
    }
}

package com.one4adarsh.flightbooking.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Establishes a request-scoped correlation id in the SLF4J {@link MDC} so that every log line
 * emitted while handling a request can be tied back to that request. The id is taken from the
 * inbound {@code X-Correlation-Id} header when present, otherwise a fresh UUID is generated, and it
 * is echoed back on the response. The MDC entry is always cleared once the request completes so ids
 * never leak across pooled threads.
 *
 * <p>Ordered to run before {@link RequestLoggingFilter} so the correlation id is present in the
 * MDC for both the request-start and request-end log lines.
 */
@Component
@Order(10)
public class CorrelationIdFilter extends OncePerRequestFilter {

    static final String CORRELATION_ID = "correlationId";
    static final String HEADER = "X-Correlation-Id";

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String correlationId = request.getHeader(HEADER);
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
        }
        MDC.put(CORRELATION_ID, correlationId);
        response.setHeader(HEADER, correlationId);
        try {
            filterChain.doFilter(request, response);
        } finally {
            MDC.remove(CORRELATION_ID);
        }
    }
}

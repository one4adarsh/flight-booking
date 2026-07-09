package com.one4adarsh.flightbooking.filter;

import com.one4adarsh.flightbooking.util.LogEvent;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Logs the start and end of every HTTP request, independent of which controller or endpoint
 * handles it, giving one consistent request-boundary log regardless of where processing fails.
 *
 * <p>Ordered to run after {@link CorrelationIdFilter} so both the request-start and request-end
 * log lines carry the request's correlation id.
 */
@Component
@Order(20)
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String method = request.getMethod();
        String path = request.getRequestURI();

        log.atInfo()
                .addKeyValue("event", LogEvent.REQUEST_START)
                .addKeyValue("httpMethod", method)
                .addKeyValue("path", path)
                .log("--> {} {}", method, path);

        long startNanos = System.nanoTime();
        try {
            filterChain.doFilter(request, response);
        } finally {
            long durationMs = (System.nanoTime() - startNanos) / 1_000_000;
            log.atInfo()
                    .addKeyValue("event", LogEvent.REQUEST_END)
                    .addKeyValue("httpMethod", method)
                    .addKeyValue("path", path)
                    .addKeyValue("status", response.getStatus())
                    .addKeyValue("durationMs", durationMs)
                    .log("<-- {} {} {} ({} ms)", method, path, response.getStatus(), durationMs);
        }
    }
}

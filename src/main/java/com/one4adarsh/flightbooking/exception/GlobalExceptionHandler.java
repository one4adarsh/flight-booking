package com.one4adarsh.flightbooking.exception;

import com.one4adarsh.flightbooking.util.LogEvent;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Translates domain exceptions and request-validation failures into RFC 9457 Problem Details
 * responses. Every body carries a stable, machine-readable {@code code} so clients can react
 * programmatically and, in particular, distinguish a permanently sold-out flight ({@code SOLD_OUT},
 * 409) from a transiently busy one ({@code FLIGHT_BUSY}, 429).
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    static final String VALIDATION_FAILED = "VALIDATION_FAILED";
    static final String UNEXPECTED_ERROR = "UNEXPECTED_ERROR";

    @ExceptionHandler(FlightNotFoundException.class)
    public ProblemDetail handleNotFound(FlightNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, ex);
    }

    @ExceptionHandler({FlightAlreadyExistsException.class, FlightSoldOutException.class})
    public ProblemDetail handleConflict(FlightBookingException ex) {
        return problem(HttpStatus.CONFLICT, ex);
    }

    @ExceptionHandler(FlightBusyException.class)
    public ProblemDetail handleBusy(FlightBusyException ex) {
        return problem(HttpStatus.TOO_MANY_REQUESTS, ex);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        List<Map<String, String>> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> Map.of(
                        "field", error.getField(),
                        "message", error.getDefaultMessage() == null ? "invalid" : error.getDefaultMessage()))
                .toList();

        String fields = fieldErrors.stream().map(error -> error.get("field")).collect(Collectors.joining(", "));
        log.atWarn()
                .addKeyValue("event", LogEvent.VALIDATION_FAILED)
                .addKeyValue("fields", fields)
                .log("Request validation failed for fields: {}", fields);

        ProblemDetail problem =
                ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Request validation failed");
        problem.setProperty("code", VALIDATION_FAILED);
        problem.setProperty("errors", fieldErrors);
        return problem;
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex) {
        log.atError()
                .addKeyValue("event", LogEvent.UNHANDLED_EXCEPTION)
                .setCause(ex)
                .log("Unhandled exception of type {}", ex.getClass().getName());

        ProblemDetail problem =
                ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred");
        problem.setProperty("code", UNEXPECTED_ERROR);
        return problem;
    }

    private ProblemDetail problem(HttpStatus status, FlightBookingException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, ex.getMessage());
        problem.setProperty("code", ex.getCode());
        return problem;
    }
}


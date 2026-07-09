## 1. Package restructuring (pure move, no behavior change)

- [ ] 1.1 Create `util/` package; move `FlightNumbers` (and its test) from `support/` into it; delete empty `support/`
- [ ] 1.2 Create `controller/` package; move `BookingController` and `FlightController` (and their tests) from `web/` into it
- [ ] 1.3 Move `GlobalExceptionHandler` (and its test) from `web/` into `exception/`
- [ ] 1.4 Create `filter/` package; move `CorrelationIdFilter` (and its test) from `web/` into it
- [ ] 1.5 Confirm `web/dto/` remains as `dto/` (top-level, not nested under `web/`); update its package declaration and all imports accordingly
- [ ] 1.6 Delete the now-empty `web/` package
- [ ] 1.7 Update all import statements across main and test sources to reflect new package names
- [ ] 1.8 Run `./mvnw test` and confirm all existing tests pass with zero behavior change

## 2. Log event enum and structured JSON logging infrastructure

- [ ] 2.1 Add `logstash-logback-encoder` dependency to `pom.xml`
- [ ] 2.2 Create `logback-spring.xml` configuring the JSON encoder as the sole appender (applies uniformly, no profile split)
- [ ] 2.3 Remove the now-superseded `logging.pattern.level` text pattern from `application.properties`
- [ ] 2.4 Create a `LogEvent` enum (e.g. in a suitable shared package) with values: `REQUEST_START`, `REQUEST_END`, `BOOKING_ATTEMPT`, `BOOKING_CONFIRMED`, `BOOKING_REJECTED`, `RESERVATION_DELAY_SIMULATED`, `FLIGHT_REGISTERED`, `FLIGHT_REGISTRATION_REJECTED`, `VALIDATION_FAILED`, `UNHANDLED_EXCEPTION`
- [ ] 2.5 Update all existing `log.*` calls in `FlightBookingService` to use `LogEvent` values as the structured `event` field instead of free-text messages
- [ ] 2.6 Add/update `FlightBookingServiceLoggingTest` to assert the `event` field on emitted log entries matches the expected `LogEvent` value for register/book success and rejection paths
- [ ] 2.7 Add a test confirming the JSON encoder produces parseable JSON output (e.g. assert a captured log line is valid JSON with expected top-level fields)

## 3. Request/response boundary logging

- [ ] 3.1 Create `RequestLoggingFilter` (`OncePerRequestFilter`) in `filter/`, registered alongside `CorrelationIdFilter`
- [ ] 3.2 Log `REQUEST_START` with HTTP method and path when a request begins
- [ ] 3.3 Log `REQUEST_END` with response status code and duration in milliseconds when a request completes (use a timer around `filterChain.doFilter`)
- [ ] 3.4 Verify filter ordering: `CorrelationIdFilter` must run before `RequestLoggingFilter` so `correlationId` is present in the MDC for both log lines
- [ ] 3.5 Add a test verifying `REQUEST_START`/`REQUEST_END` log events are emitted with expected fields for a sample request

## 4. Exception handler logging

- [ ] 4.1 Add logging of `VALIDATION_FAILED` (with failing field names) in `GlobalExceptionHandler.handleValidation`
- [ ] 4.2 Add a catch-all `@ExceptionHandler(Exception.class)` that logs `UNHANDLED_EXCEPTION` (with exception details) before returning a generic 500 Problem Details response
- [ ] 4.3 Add/extend `GlobalExceptionHandlerTest` to assert both new logging behaviors

## 5. Reservation latency simulation

- [ ] 5.1 Create `BookingLatencySimulator` interface with a `simulate()` method
- [ ] 5.2 Implement a no-op `BookingLatencySimulator` (does nothing)
- [ ] 5.3 Implement the production `BookingLatencySimulator` bean: sleeps a random duration uniformly distributed between `booking.reservation-delay-min-ms` and `booking.reservation-delay-max-ms`, then logs `RESERVATION_DELAY_SIMULATED` with the sampled delay and flight number
- [ ] 5.4 Add `booking.reservation-delay-min-ms=500` and `booking.reservation-delay-max-ms=1000` to `application.properties`
- [ ] 5.5 Change `booking.lock-timeout-ms` default from `200` to `750` in `application.properties`
- [ ] 5.6 Inject `BookingLatencySimulator` into `FlightBookingService`; call `simulate()` immediately after acquiring the per-flight lock, before `reserveOneSeat()`, only within `book()` (not `registerFlight()`)
- [ ] 5.7 Wire the production bean as the default Spring-managed `BookingLatencySimulator`
- [ ] 5.8 Add a unit test for the production `BookingLatencySimulator` asserting sampled delays always fall within `[reservation-delay-min-ms, reservation-delay-max-ms]` and that `RESERVATION_DELAY_SIMULATED` is logged
- [ ] 5.9 Add a test confirming `registerFlight()` does not invoke the latency simulator (e.g. via a mock/spy asserting zero interactions)

## 6. Concurrency test updates

- [ ] 6.1 Update `FlightBookingServiceConcurrencyTest.concurrentBookingsNeverExceedCapacity` to construct `FlightBookingService` with the no-op `BookingLatencySimulator`, keeping it fast and deterministic
- [ ] 6.2 Add a new test (2-5 concurrent booking attempts on one flight) constructing `FlightBookingService` with the real randomized `BookingLatencySimulator`, asserting at least one `FlightBusyException` occurs under real timing
- [ ] 6.3 Keep the existing reflection-based `bookRejectsAsBusyWhenLockCannotBeAcquiredInTime` test as a fast, deterministic regression guard
- [ ] 6.4 Update any other tests/call sites constructing `FlightBookingService` directly to pass an explicit `BookingLatencySimulator`

## 7. Concurrency demonstration script

- [ ] 7.1 Write a shell script (curl + xargs/parallel) that registers a flight with a small capacity, then fires N concurrent `POST /bookings` requests at it over real HTTP
- [ ] 7.2 Script tallies and prints the count of `201`, `409`, and `429` responses
- [ ] 7.3 Document how to run the script (prerequisites: running app) in the README
- [ ] 7.4 Add an assertion mode to the script (non-zero exit code) if the booked count does not equal the flight's capacity, so it doubles as an executable correctness check, not just a manual demo

## 8. Documentation updates

- [ ] 8.1 Update README's package layout (LLD section) to reflect the new package names
- [ ] 8.2 Update README's configuration section with the new delay properties and changed timeout default
- [ ] 8.3 Update README's HLD diagram to reflect `controller/`, `filter/`, `exception/`, `util/`
- [ ] 8.4 Note the new mandatory booking latency (500-1000ms) as an explicit behavioral/API change in the README

## 9. Final verification

- [ ] 9.1 Run full test suite (`./mvnw test`) and confirm all tests pass
- [ ] 9.2 Manually run the demo script against a locally running instance and confirm a genuine mix of 201/429 outcomes is observed
- [ ] 9.3 Manually inspect JSON log output for a sample request/booking flow, confirming `REQUEST_START`, `BOOKING_ATTEMPT`, `RESERVATION_DELAY_SIMULATED`, `BOOKING_CONFIRMED`/`BOOKING_REJECTED`, `REQUEST_END` all appear with `correlationId` and expected fields

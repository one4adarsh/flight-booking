## Context

The service is a small Spring Boot 4.1 / Java 21 app with a package-by-layer structure. Two independent problems motivate this change:

1. **Naming/layout drift from Spring convention**: `web/` bundles controllers, DTOs, a filter, and an exception handler together; `support/` holds a single stateless helper. Neither name is what a Spring engineer expects (`controller/`, `util/`).
2. **Incomplete, unstructured observability**: logging exists only inside `FlightBookingService`. There is no request-boundary log (entry/exit, status, duration), and `GlobalExceptionHandler` never logs the validation and unmapped-exception cases it handles. Log lines are plain SLF4J pattern text, not machine-parseable JSON.
3. **The bounded-contention guarantee is practically undemonstrable**: `tryLock(200ms)` almost never actually blocks because the critical section (`reserveOneSeat()`) executes in microseconds. The only test that exercises the `FlightBusyException` path does so by reflectively pre-seeding and holding a lock from a second thread — it proves the code path exists, not that it manifests under realistic load.

Constraints: no persistence layer, no external services, in-memory only. Existing test suite (44 tests) must continue to pass, and the large-scale concurrency test (500 attempts, single flight) must stay fast since the lock now needs to serialize is no longer free.

## Goals / Non-Goals

**Goals:**
- Rename/relocate packages to standard Spring conventions with zero behavior change.
- Give every request a traceable start/end log line, and make silent failure paths (validation, unmapped exceptions) log.
- Move to structured JSON logging with a fixed, enumerated set of event names.
- Make the reservation-lock timeout behavior genuinely observable under real concurrent load by introducing a mandatory, randomized processing delay during booking, and re-tune the timeout so both outcomes (success and busy) are reachable.
- Provide a real, runnable way (script + adapted/added tests) to demonstrate the no-overbooking and bounded-contention guarantees end-to-end.

**Non-Goals:**
- No new persistence, external service integration, or authentication.
- No environment/profile-specific logging behavior (JSON applies uniformly).
- No change to the booking domain model (still one seat per booking, no cancellations).
- No metrics/tracing system (Micrometer, distributed tracing) — out of scope, logging only.

## Decisions

### 1. Package renames are a pure move, no behavior change
`support/` → `util/`; `web/` splits into `controller/` (controllers only), `dto/` (unchanged), `exception/` (gains `GlobalExceptionHandler`), and a new `filter/` (gains `CorrelationIdFilter` and the new `RequestLoggingFilter`). Rationale: matches the naming already used for `service/`/`repository/` (layer-named, singular-concern packages) and removes framework-agnostic-sounding names (`web`, `support`) in favor of Java/Spring-idiomatic ones. Alternative considered: keep `web/` as a thin package for `filter/`+`controller/` combined — rejected because it re-creates the original ambiguity the user explicitly flagged.

### 2. Request/response tracing via a dedicated `RequestLoggingFilter`, not per-controller logging
A single `OncePerRequestFilter` (alongside `CorrelationIdFilter`) wraps every request and logs a start event (method, path) and an end event (status, duration ms), giving one consistent boundary log regardless of which controller/endpoint handles it. Alternative considered: log entry/exit inside each controller method — rejected as it duplicates boilerplate per endpoint and misses requests that fail before reaching a controller (e.g. malformed routes).

### 3. Structured JSON logging via a Logback encoder, applied uniformly
Add a JSON-producing Logback encoder (e.g. `logstash-logback-encoder`) configured in `logback-spring.xml`, replacing the current `logging.pattern.level` text pattern, active in all environments (no dev/prod split), so every field already in the MDC (`correlationId`, `flightNumber`) becomes a queryable JSON field automatically. Alternative considered: keep text logs and parse with grok/regex downstream — rejected as strictly worse than emitting structured data natively.

### 4. Log event names as an enum, not free-text strings
Introduce a `LogEvent` enum (e.g. `REQUEST_START`, `REQUEST_END`, `BOOKING_ATTEMPT`, `BOOKING_CONFIRMED`, `BOOKING_REJECTED`, `RESERVATION_DELAY_SIMULATED`, `VALIDATION_FAILED`, `UNHANDLED_EXCEPTION`) used as the `event` field value on every structured log call across filters, service, and exception handler. Rationale: compile-time-checked, greppable, single source of truth for what events exist; prevents naming drift across classes. Alternative considered: freeform strings per call site — rejected, this is exactly the drift the enum prevents.

### 5. Reservation latency simulation via an injected strategy (`BookingLatencySimulator`)
Introduce an interface with a single method (e.g. `simulate()`) called by `FlightBookingService.book()` immediately after acquiring the per-flight lock, before `reserveOneSeat()`. The production Spring bean sleeps a random duration uniformly distributed in `[reservation-delay-min-ms, reservation-delay-max-ms]` (default 500-1000ms) and logs `RESERVATION_DELAY_SIMULATED` with the sampled delay. This is real production behavior (not demo/profile-gated) — every `book()` call incurs it. Alternative considered: inline `Thread.sleep` guarded by a property flag directly in the service — rejected because it couples core business logic to a sleep concern and cannot be swapped out cleanly for the fast correctness test; the strategy interface keeps `FlightBookingService` unaware of *how* the delay is produced and lets tests inject a no-op implementation without any flag/profile plumbing.

### 6. Lock timeout re-tuned to 750ms
With delay now uniformly distributed across [500,1000]ms, `booking.lock-timeout-ms` moves from its old default (200ms — chosen when the critical section was near-instant) to 750ms, the midpoint of the delay range. This means a request waiting behind another in-flight booking on the same flight has a genuine, roughly even chance of either acquiring the lock in time or being rejected `429 FLIGHT_BUSY`, which is what makes the bounded-contention behavior demonstrable rather than theoretical.

### 7. Splitting the concurrency test in two
- The existing large-scale test (`concurrentBookingsNeverExceedCapacity`, 500 attempts on one flight) is adapted to construct `FlightBookingService` with a no-op `BookingLatencySimulator`, so it continues to run in milliseconds and isolates the no-overbooking invariant from timing concerns.
- A new small-scale test (2-5 concurrent attempts on one flight) constructs the service with the real randomized simulator and asserts that at least one attempt genuinely receives `FlightBusyException` under real timing, replacing the reflection-based lock pre-seeding approach as the primary proof of the bounded-contention behavior (the reflection-based test may be kept or removed — see tasks).

### 8. Demonstration script over a load-testing framework
A small shell script (curl + xargs/parallel) fires N concurrent `POST /bookings` at a single registered flight over real HTTP and tallies 201/409/429 outcomes. Chosen over a load-testing tool (k6/Gatling/JMeter) because it requires no new tooling dependency and is immediately runnable by anyone with `curl`, matching the project's minimal-dependency ethos. Its correctness assertion is "never overbooked" (booked count never exceeds capacity) plus full outcome accounting, not "booked count equals capacity": under a full-parallelism single-shot burst with a bounded lock-acquire timeout, some attempts can legitimately be rejected as busy (429) before the flight is genuinely sold out, so seats can go unbooked without any bug being present.

## Risks / Trade-offs

- **[Risk] Every `POST /bookings` call now costs 500-1000ms, a real latency regression for any real caller.** → Mitigation: this is an explicit, accepted trade-off (confirmed with stakeholder) to make the bounded-contention behavior real; documented in the README/API impact section.
- **[Risk] Raising the timeout to 750ms could still occasionally starve the servlet thread pool under very bursty load, since each held lock now blocks a thread for up to ~1750ms (delay + wait) worst case.** → Mitigation: unchanged from today's design intent — `tryLock` still bounds worst case; document the new worst-case latency in the README's "what could be improved" section (e.g. thread-pool sizing, async processing) as a follow-up, not blocking this change.
- **[Risk] JSON logging applied uniformly makes local console output harder to eyeball during development.** → Mitigation: accepted per explicit decision; developers can pipe through `jq` locally if needed.
- **[Risk] Splitting the concurrency test changes its public behavior/signature (constructor now takes a `BookingLatencySimulator`).** → Mitigation: this is an internal test-only constructor change, no production API is affected; update all call sites in the same change.

## Migration Plan

1. Move packages first (pure rename/move), run full test suite to confirm zero behavior change before adding new behavior.
2. Add `BookingLatencySimulator` interface + no-op and real implementations; wire the real one as the default Spring bean; update `FlightBookingService` constructor and all call sites (production wiring + tests).
3. Add logging: `LogEvent` enum, `RequestLoggingFilter`, `GlobalExceptionHandler` logging, JSON encoder config.
4. Retune `booking.lock-timeout-ms` to 750 and add the two new/adapted concurrency tests.
5. Add the demo script last, once real busy/success split is observable end-to-end.

No rollback complexity: this is a single deployable artifact with no data migration; reverting is a plain code revert.

## Open Questions

- Should the old reflection-based `bookRejectsAsBusyWhenLockCannotBeAcquiredInTime` test be removed now that a real-timing test exists, or kept as a fast, deterministic complement? (Default assumption for tasks: keep both — the reflection test is still useful as a fast, deterministic regression guard.)

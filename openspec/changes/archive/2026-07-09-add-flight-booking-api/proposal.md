## Why

The service currently has no functional endpoints. We need a REST API that lets clients register flights and book seats on them, while guaranteeing that a flight can never be overbooked, even under concurrent booking requests.

## What Changes

- Add `POST /flights` to register a flight with a `flightNumber` and a fixed seat `capacity`.
- Add `POST /bookings` to book a single seat for a named passenger on a known flight (`flightNumber` supplied in the request body). One booking reserves exactly one seat for one passenger.
- Enforce a hard no-overbooking invariant: a booking succeeds only while the flight has at least one available seat.
- Guard the seat reservation against concurrent requests using a per-flight lock with a bounded acquisition timeout, distinguishing a permanently sold-out flight (`409`) from a transiently contended flight (`429`).
- Return consistent, machine-readable errors using RFC 9457 Problem Details with a stable `code` field.
- Apply request validation (format vs. state) mapping to `400`, `404`, and `409` as appropriate.
- Emit structured logs (SLF4J structured arguments + MDC) for every booking attempt, success, and rejection.
- Add OpenAPI documentation for all endpoints.
- Accompany each functional group of work with its own tests (unit or web-slice), plus an end-to-end integration test and a dedicated concurrency test proving the no-overbooking invariant.
- All storage is in-memory; no persistence, no authentication, no flight search, and no booking-retrieval endpoints.

## Capabilities

### New Capabilities

- `flight-registration`: Registering a flight with a unique flight number and a fixed seat capacity so bookings have inventory to draw from.
- `flight-booking`: Booking a single seat for a passenger on a known flight, enforcing the no-overbooking invariant under concurrency and returning appropriate status codes.
- `api-observability`: Structured logging of booking actions and OpenAPI documentation of the exposed endpoints.

### Modified Capabilities

<!-- None: this is the first functional capability set. -->

## Impact

- New Spring MVC controllers, service layer, in-memory repositories, request/response DTOs, domain exceptions, and a centralized exception handler.
- New dependency: springdoc-openapi (version to be confirmed compatible with the current Spring Boot line).
- Existing dependencies already present: `spring-boot-starter-webmvc`, `spring-boot-starter-validation`, and their test starters.
- No database, migrations, or external integrations introduced.

## Context

The service is a Spring Boot (Java 21) application with no functional endpoints yet. It must expose a small REST API for registering flights and booking seats, backed entirely by in-memory storage. The defining constraint is correctness under concurrency: a flight must never be overbooked, even when many booking requests for the same flight arrive simultaneously. There is no persistence, authentication, search, or booking-retrieval requirement.

## Goals / Non-Goals

**Goals:**
- Provide `POST /flights` (register) and `POST /bookings` (book one seat) endpoints with correct HTTP semantics.
- Guarantee the no-overbooking invariant under concurrent load.
- Distinguish a permanently sold-out flight from a transiently contended one via distinct status codes.
- Return consistent, machine-readable error responses.
- Emit structured logs for every booking action.
- Document all endpoints via OpenAPI.

**Non-Goals:**
- Persistence / database. Storage is in-memory only.
- Authentication, authorization, rate limiting.
- Flight search, destination logic, or any booking-retrieval (GET) endpoints.
- Seat selection, multi-passenger parties, cancellations, or payment.

## Decisions

### Endpoints and resource shape
- `POST /flights` with body `{ flightNumber, capacity }`; `POST /bookings` with body `{ flightNumber, passengerName }`.
- **Decision:** `/bookings` is a flat, top-level resource carrying `flightNumber` in the body rather than nesting under `/flights/{flightNumber}/bookings`.
  - *Rationale:* A booking is its own resource; a flat POST reads as "create a booking" and keeps the request self-contained.
  - *Alternative considered:* Nested route — rejected as it splits the identifier between path and body without benefit here.

### Booking granularity
- One booking = one passenger = one seat. The invariant reduces to `availableSeats > 0`.
  - *Rationale:* Keeps the critical section to a single decrement and removes partial-booking edge cases.
  - *Alternative considered:* Multi-passenger party per request — deferred as out of scope; would reintroduce all-or-nothing party arithmetic.

### Concurrency control (the core decision)
- **Decision:** Per-flight `ReentrantLock` held in a `ConcurrentHashMap<flightNumber, ReentrantLock>`, acquired with `tryLock(timeout)`. Inside the lock: check `availableSeats > 0`, decrement, record booking, mint booking id.
  - Acquired within timeout: proceed → `201` on success, `409` when no seats remain.
  - Not acquired within timeout: return `429` (load-shed) to bound how long a request thread is held.
  - *Rationale:* Different flights never block each other (per-flight granularity). The lock provides a single atomic critical section for "check + decrement + record". `tryLock(timeout)` bounds worker-thread capture so a stampede on one hot flight cannot starve the servlet thread pool — it degrades to fast, cheap load-shedding instead of unbounded latency.
  - *Alternatives considered:*
    - Single global `synchronized` — rejected: serializes all flights, false contention.
    - `ConcurrentHashMap.compute()` / plain `lock()` — correct, but an unbounded wait on a hot flight can exhaust the servlet thread pool and starve unrelated requests.
    - `AtomicInteger` CAS retry loop — lock-free, but burns CPU spinning under extreme single-flight contention and does not cover recording the booking atomically with the decrement.
    - `Semaphore(capacity)` per flight — permits model seats well and reject is non-blocking, but a separate critical section is still needed to record the booking and mint the id; the lock unifies both.

### Status codes and error model
- **Decision:** RFC 9457 Problem Details (`ProblemDetail`) with a custom `code` property, produced by a single `@RestControllerAdvice`.
  - Mapping: `400 VALIDATION_FAILED`, `404 FLIGHT_NOT_FOUND`, `409 FLIGHT_EXISTS` (duplicate register), `409 SOLD_OUT` (permanent — do not retry), `429 FLIGHT_BUSY` (transient — retry with backoff).
  - *Rationale:* Framework-native standard, no extra dependency, machine-readable `code` lets clients act programmatically and distinguishes sold-out (`409`) from busy (`429`).
  - *Alternative considered:* Custom error DTO — rejected in favor of the standardized media type.

### Validation
- **Decision:** Two layers. Layer 1 — Bean Validation (`@Valid`) on request DTOs for format (`@NotBlank`, `@Positive`) → `400` before any business logic. Layer 2 — domain/state checks in the service → `404` / `409` / `429`.
  - *Rationale:* Separates stateless format validation from stateful business rules; each maps cleanly to a status code.

### flightNumber normalization
- **Decision:** Normalize `flightNumber` to trimmed uppercase on both endpoints so `aa100` and `AA100` refer to the same flight. Duplicate registration returns `409 FLIGHT_EXISTS`.
  - *Rationale:* Prevents accidental duplicate flights and mismatched booking lookups.

### Storage
- **Decision:** In-memory `ConcurrentHashMap` for flights and for bookings. `Flight` holds `{ flightNumber, capacity, availableSeats }`; `availableSeats` starts at `capacity` and is decremented under the lock. `capacity` is retained as the immutable original.
  - *Rationale:* Tracking `availableSeats` makes the booking check a direct read with no subtraction.

### Logging
- **Decision:** SLF4J structured arguments plus MDC (e.g., `correlationId`, `flightNumber`) on the default text format; log booking attempt, success, and rejection.
  - *Rationale:* Structured, greppable logs for every action with no additional dependency.

### OpenAPI
- **Decision:** springdoc-openapi for endpoint documentation.
  - *Rationale:* Standard Spring MVC OpenAPI generator.

## Risks / Trade-offs

- **springdoc compatibility with the current Spring Boot line** → Verify and pin a compatible springdoc version before wiring it in; if none is available yet, fall back to a manually defined OpenAPI configuration bean. This is the primary open unknown.
- **`tryLock` timeout tuning** → Too low yields spurious `429`s under normal load; too high approaches unbounded waiting. Choose a small, documented default and expose it as a constant/config value.
- **Lock-map growth** → Per-flight lock entries accumulate for the process lifetime. Acceptable for an in-memory, non-persistent service; note as a known limitation.
- **Deterministically testing the `429` path** → It is timing-dependent. Assert the hard invariant (exactly `capacity` successes, `availableSeats == 0`) deterministically via a concurrency test; cover `429` best-effort by holding the lock artificially.
- **In-memory only** → All state is lost on restart. This is an explicit constraint, not a defect.

## Open Questions

- Exact springdoc version compatible with the current Spring Boot version — to be confirmed during implementation.
- Final `tryLock` timeout default value.

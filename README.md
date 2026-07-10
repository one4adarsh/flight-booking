# Flight Booking API

A small, production-shaped REST API for booking flight seats, built with **Spring Boot 4.1** and **Java 21**. Clients register flights and book single seats; the service guarantees a flight is **never overbooked**, even under heavy concurrent load, using in-memory storage only.

> **⚠️ Behavioral note:** every `POST /bookings` call incurs a **mandatory, real reservation-processing delay of 500-1000ms** (see [`booking.reservation-delay-min-ms`/`-max-ms`](#-running-the-service)). This models the latency of a real downstream reservation call and is what makes the bounded-contention (busy vs. success) behavior genuinely demonstrable, not theoretical — see [The no-overbooking guarantee](#the-no-overbooking-guarantee-the-interesting-part) and [Demonstrating Bounded Concurrency](#-demonstrating-bounded-concurrency). This is an intentional, accepted trade-off, not a bug: `POST /bookings` is no longer near-instant.

---

## 🆕 Improvements Over the Previous Version

This iteration builds on the original submission with:

- **Realistic reservation latency:** `POST /bookings` now incurs a real, randomized 500-1000ms processing delay (`BookingLatencySimulator`), making the lock's bounded-wait/busy-timeout behavior genuinely observable under real timing instead of only in synthetic tests.
- **Bounded concurrency, demonstrated:** `scripts/concurrency-demo.sh` fires concurrent bookings over real HTTP and tallies `201`/`409`/`429` outcomes as an executable correctness check, plus new concurrency tests exercise the realistic latency path.
- **Tuned lock timeout:** `booking.lock-timeout-ms` was increased to the midpoint of the simulated delay range to better balance rejecting busy requests vs. spurious `429`s.
- **Structured, correlated logging:** JSON-style log events (`util/LogEvent`) with a per-request `correlationId` propagated via MDC (`CorrelationIdFilter`), request/response boundary logging (`RequestLoggingFilter`), and logging in `GlobalExceptionHandler` for validation and unhandled-exception cases.
- **Cleaner package structure:** code reorganized into `controller` / `dto` / `filter` / `exception` / `service` / `repository` / `domain` / `util`, with imports updated accordingly.

---

## 🧰 Technical Details & Requirements

To build and run this project you need **JDK 21+**. Everything else (Maven, all libraries) is resolved automatically by the Maven wrapper — no global Maven install required.

| Component             | Version            | Notes                                                                                            |
|-----------------------|--------------------|--------------------------------------------------------------------------------------------------|
| **Java (JDK)**        | **21+** (required) | Compilation target is Java 21; tested on newer JDKs too.                                         |
| **Spring Boot**       | **4.1.0**          | Uses Boot 4's modular starters (`spring-boot-starter-webmvc`, `spring-boot-starter-validation`). |
| **Spring Framework**  | 7.x                | Pulled in transitively by Spring Boot 4.1.                                                       |
| **Maven**             | 3.9.16             | Provided by the wrapper (`./mvnw`) — no manual install needed.                                   |
| **springdoc-openapi** | 3.0.3              | Boot 4-compatible line; serves OpenAPI + Swagger UI.                                             |
| **JUnit Jupiter**     | 6.0.3              | Managed by the Boot 4.1 parent.                                                                  |
| **Mockito**           | 5.23.0             | Via `@MockitoBean` in web-slice tests.                                                           |
| **AssertJ**           | 3.27.7             | Fluent test assertions.                                                                          |
| **Build tool**        | Maven wrapper      | `./mvnw` (Unix) / `mvnw.cmd` (Windows).                                                          |

> **Storage:** in-memory only (`ConcurrentHashMap`). No database, migrations, or external services are required to run. **No authentication, authorization, or rate limiting** is included, by design.

---

## 🤖 AI-Assisted Development

This project was built using two AI tooling systems working together: OpenSpec for spec-driven planning and GitNexus for safe, graph-informed code navigation and changes.

### OpenSpec — spec-driven change workflow

[OpenSpec](https://github.com/Fission-AI/OpenSpec) turns a feature request into a reviewable, phased plan **before** any code is written, then drives implementation task-by-task.

| Phase       | Command                       | What it did here                                                                                                                                                                        |
|-------------|-------------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Explore** | `/opsx:explore`               | Interactive design dialogue — pinned down the booking granularity (1 booking = 1 seat), the concurrency strategy, and the error model, capturing every decision + rejected alternative. |
| **Propose** | `/opsx:propose`               | Generated 4 artifacts: `proposal.md`, `design.md`, delta `specs/`, and a `tasks.md` broken into 10 groups / 46 checkboxed tasks (with tests folded into each group).                    |
| **Apply**   | `/opsx:apply <change> task-N` | Implemented one task group at a time, checking off tasks and running tests after each.                                                                                                  |
| **Verify**  | `/opsx:verify <change>`       | Cross-checked implementation against specs/design across 3 dimensions: completeness, correctness, coherence.                                                                            |
| **Archive** | `/opsx:archive <change>`      | Synced delta specs into the living `openspec/specs/` source-of-truth and moved the change to `openspec/changes/archive/`.                                                               |

**Result:** every requirement is traceable from `openspec/specs/**` → implementation → test. Browse `openspec/changes/archive/` to see the full design record.

### GitNexus — code knowledge graph

[GitNexus](https://gitnexus.dev) indexes the repo into a queryable knowledge graph (symbols, call edges, execution flows) exposed via MCP tools.

| Capability                  | Used for                                                                                                                                                                  |
|-----------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **`impact`**                | Blast-radius analysis *before editing a symbol* — e.g. before adding logging to `FlightBookingService.book`, confirming its only caller and that the change was low-risk. |
| **`query`** / **`context`** | Finding execution flows and a 360° view of a symbol (callers, callees, participating processes) instead of blind grepping.                                                |
| **`detect_changes`**        | Mapping uncommitted diffs to affected symbols and flows before committing.                                                                                                |
| **`explain`**               | Surfacing taint / source→sink findings for security review.                                                                                                               |

**How to use it:** the graph is served over MCP. Ask the agent things like *"what breaks if I change `reserveOneSeat`?"*, *"how does a booking flow through the code?"*, or *"is it safe to rename this?"* — see the skill files under `.claude/skills/gitnexus/` for the full command reference. Re-index after large changes with `node .gitnexus/run.cjs analyze`.

---

## 🪾 Design & Architecture

### Functional
- [flight-booking](openspec/specs/flight-booking/spec.md)
- [flight-registration](openspec/specs/flight-registration/spec.md)
- [api-observability](openspec/specs/api-observability/spec.md)

### Technical
- add-flight-booking-api - [design](openspec/changes/archive/2026-07-09-add-flight-booking-api/design.md), [proposal](openspec/changes/archive/2026-07-09-add-flight-booking-api/proposal.md), [tasks](openspec/changes/archive/2026-07-09-add-flight-booking-api/tasks.md)
- restructure-and-add-observability [design](openspec/changes/archive/2026-07-10-restructure-and-add-observability/design.md), [proposal](openspec/changes/archive/2026-07-10-restructure-and-add-observability/proposal.md), [tasks](openspec/changes/archive/2026-07-10-restructure-and-add-observability/tasks.md)

---

## 🏗️ High-Level Design (HLD)

```
                         ┌─────────────────────────────────────────────────┐
   HTTP client           │              Flight Booking Service             │
   (curl / Swagger)      │                                                 │
        │                │   filter/  CorrelationIdFilter (@Order 10)      │
        │  POST /flights │   │        RequestLoggingFilter (@Order 20)     │
        ├───────────────►│   │        → correlationId in MDC + REQUEST_*   │
        │  POST /bookings│   │        log events                           │
        │                │   ▼                                            │
        │                │   ┌────────────────┐                           │
        │                │   │  controller/   │◄──── @Valid dto/ request  │
        │                │   │  Controllers   │                            │
        │                │   └──────┬─────────┘                            │
        │                │          │ delegates                            │
        │                │   ┌──────▼─────────┐                            │
        │                │   │  service/      │  per-flight ReentrantLock  │
        │                │   │  FlightBooking │  + tryLock(timeout)        │
        │                │   │  Service       │  + BookingLatencySimulator │
        │                │   └──────┬─────────┘  → no overbooking          │
        │                │          │                                      │
        │                │   ┌──────▼─────────┐   ┌──────────────────┐     │
        │                │   │  repository/   │   │ domain/          │     │
        │                │   │  ConcurrentMap │   │ Flight / Booking │     │
        │                │   └────────────────┘   └──────────────────┘     │
        │                │                                                 │
        │   error?       │   exception/GlobalExceptionHandler              │
        │◄────────────── │   (@RestControllerAdvice) → RFC 9457 Problem-   │
        │  ProblemDetail │   Detail + `code` (FLIGHT_EXISTS / SOLD_OUT / …)│
        │                │   + structured VALIDATION_FAILED/UNHANDLED_     │
        │                │     EXCEPTION log events                        │
                         └─────────────────────────────────────────────────┘
```

**Design principles**
- **Layered:** `controller` → `service` → `repository` / `domain`. Domain exceptions stay HTTP-agnostic; HTTP status is chosen only in `exception/GlobalExceptionHandler`.
- **In-memory only:** two `ConcurrentHashMap`-backed repositories. No database, no persistence, no external calls.
- **No overbooking is the core invariant** — enforced in the service, proven by dedicated concurrency tests (including one under realistic simulated timing — see below).
- **Machine-readable errors:** RFC 9457 Problem Details with a stable `code` so clients can react programmatically, and crucially distinguish a *permanently* sold-out flight (`409`) from a *transiently* busy one (`429`).
- **Observability built in:** structured JSON logs (`event` field via a `util/LogEvent` enum) with a per-request `correlationId` propagated through the MDC, request/response boundary logging (`filter/RequestLoggingFilter`), exception-handler logging, plus generated OpenAPI docs.

---

## 🔩 Low-Level Design (LLD)

### Package layout

```
com.one4adarsh.flightbooking
├── FlightBookingApplication          # Spring Boot entry point
├── config/
│   └── OpenApiConfig                 # OpenAPI document metadata bean
├── controller/
│   ├── FlightController              # POST /flights  → 201
│   └── BookingController             # POST /bookings → 201 + BookingResponse
├── dto/
│   ├── FlightRegistrationRequest     # @NotBlank flightNumber, @NotNull @Positive capacity
│   ├── BookingRequest                # @NotBlank flightNumber, @NotBlank passengerName
│   └── BookingResponse               # bookingId, flightNumber, passengerName
├── filter/
│   ├── CorrelationIdFilter           # @Order(10) — OncePerRequestFilter → correlationId in MDC
│   └── RequestLoggingFilter          # @Order(20) — logs REQUEST_START/REQUEST_END + durationMs
├── exception/
│   ├── GlobalExceptionHandler        # @RestControllerAdvice → RFC 9457 ProblemDetail + logging
│   ├── FlightBookingException        # abstract base, carries stable `code`
│   ├── FlightAlreadyExistsException  # 409 FLIGHT_EXISTS
│   ├── FlightNotFoundException       # 404 FLIGHT_NOT_FOUND
│   ├── FlightSoldOutException        # 409 SOLD_OUT
│   └── FlightBusyException           # 429 FLIGHT_BUSY
├── service/
│   ├── FlightBookingService          # registration + booking; per-flight locking
│   ├── BookingLatencySimulator       # interface: simulate() — reservation latency strategy
│   ├── RandomBookingLatencySimulator # production bean: real random 500-1000ms delay
│   └── NoOpBookingLatencySimulator   # test-only: does nothing (fast, deterministic)
├── repository/
│   ├── FlightRepository              # ConcurrentHashMap<String, Flight>, saveIfAbsent
│   └── BookingRepository             # ConcurrentHashMap<String, Booking>
├── domain/
│   ├── Flight                        # flightNumber, capacity, mutable availableSeats
│   └── Booking                       # record {bookingId, flightNumber, passengerName}
└── util/
    ├── FlightNumbers                 # normalize(): trim + uppercase
    └── LogEvent                      # enum of structured `event` log field values
```

### The no-overbooking guarantee (the interesting part)

The booking hot path is serialized **per flight** so different flights never contend with each other:

```java
// FlightBookingService.book(...) — simplified
String normalized = FlightNumbers.normalize(flightNumber);          // "aa100" == "AA100"
Flight flight = flightRepository.findByFlightNumber(normalized)
        .orElseThrow(() -> new FlightNotFoundException(normalized)); // → 404

ReentrantLock lock = flightLocks.computeIfAbsent(normalized, k -> new ReentrantLock());
boolean acquired = false;
try {
    acquired = lock.tryLock(lockTimeoutMillis, MILLISECONDS);        // bounded wait
    if (!acquired) throw new FlightBusyException(normalized);        // → 429 (transient)
    bookingLatencySimulator.simulate(normalized);                    // simulated reservation delay
    if (!flight.reserveOneSeat()) throw new FlightSoldOutException(normalized); // → 409 (permanent)
    Booking booking = Booking.create(normalized, passengerName);
    bookingRepository.save(booking);
    return booking;                                                  // → 201
} finally {
    if (acquired) lock.unlock();
}
```

**Why this works**
- `reserveOneSeat()` does a combined *check-and-decrement* and only ever runs while the flight's lock is held, so `availableSeats` can never go below zero — no overbooking, ever.
- `tryLock(timeout)` **bounds** how long a request waits. Under a burst, excess requests are shed as `429 FLIGHT_BUSY` (retryable) instead of piling up and starving the servlet thread pool. This keeps *sold-out* (`409`, don't retry) cleanly distinct from *busy* (`429`, retry with backoff).
- The lock's happens-before guarantees make the plain `int availableSeats` safely visible across threads without `volatile`.
- **`bookingLatencySimulator.simulate(...)` is a real, production behavior — not a demo toggle.** It sleeps a random duration uniformly distributed in `[booking.reservation-delay-min-ms, booking.reservation-delay-max-ms]` (default 500-1000ms) while the lock is held, modeling the latency of a real downstream reservation call. This is what makes the lock's bounded-wait/busy-timeout behavior genuinely exercised under real timing rather than only in synthetic tests — see [Demonstrating Bounded Concurrency](#-demonstrating-bounded-concurrency). It's injected as a `BookingLatencySimulator` strategy (`RandomBookingLatencySimulator` in production, a no-op in fast/deterministic tests) so `FlightBookingService` stays unaware of *how* the delay is produced. Applies only to `book()`, never to `registerFlight()`.

### Request → status mapping

| Condition                       | HTTP                    | `code`                                     |
|---------------------------------|-------------------------|--------------------------------------------|
| Flight registered / seat booked | `201 Created`           | —                                          |
| Blank/invalid field (format)    | `400 Bad Request`       | `VALIDATION_FAILED` (+ per-field `errors`) |
| Booking an unknown flight       | `404 Not Found`         | `FLIGHT_NOT_FOUND`                         |
| Duplicate flight registration   | `409 Conflict`          | `FLIGHT_EXISTS`                            |
| Flight full                     | `409 Conflict`          | `SOLD_OUT`                                 |
| Lock not acquired in time       | `429 Too Many Requests` | `FLIGHT_BUSY`                              |

---

## 🚀 Running the Service

**Prerequisites:** JDK 21+ (the Maven wrapper handles Maven itself).

```bash
# From the project root
./mvnw spring-boot:run
```

The API starts on **http://localhost:8080**.

| Endpoint     | URL                                   |
|--------------|---------------------------------------|
| OpenAPI JSON | http://localhost:8080/v3/api-docs     |
| Swagger UI   | http://localhost:8080/swagger-ui.html |

**Run the tests** (58 tests: unit, web-slice, concurrency, and full-stack e2e):

```bash
./mvnw test
```

**Build a runnable jar:**

```bash
./mvnw clean package
java -jar target/flight-booking-0.0.1-SNAPSHOT.jar
```

**Configuration** (`src/main/resources/application.properties`):

```properties
# Max time a booking waits for a flight's reservation lock before being rejected as 429.
# Tuned to the midpoint of the simulated reservation delay below.
booking.lock-timeout-ms=5000

# Simulated reservation latency applied to every booking attempt (e.g. modeling a downstream
# inventory/payment call), uniformly distributed in this range. Real production behavior, not a
# demo toggle — see "The no-overbooking guarantee" above.
booking.reservation-delay-min-ms=500
booking.reservation-delay-max-ms=1000
```

---

## 📡 Example Requests

### 1. Register a flight → `201 Created`

```bash
curl -i -X POST http://localhost:8080/flights \
  -H 'Content-Type: application/json' \
  -d '{"flightNumber":"AA100","capacity":1}'
```
```
HTTP/1.1 201 Created
```

### 2. Book a seat → `201 Created`

```bash
curl -s -X POST http://localhost:8080/bookings \
  -H 'Content-Type: application/json' \
  -d '{"flightNumber":"AA100","passengerName":"Ada"}'
```
```json
{
  "bookingId": "3be8387b-0b7e-4f1d-9253-503cd4ad7361",
  "flightNumber": "AA100",
  "passengerName": "Ada"
}
```

### 3. Overbook a full flight → `409 SOLD_OUT`

Note `aa100` (lowercase) resolves to the same flight — flight numbers are normalized.

```bash
curl -s -X POST http://localhost:8080/bookings \
  -H 'Content-Type: application/json' \
  -d '{"flightNumber":"aa100","passengerName":"Bob"}'
```
```json
{
  "detail": "Flight AA100 is sold out",
  "instance": "/bookings",
  "status": 409,
  "title": "Conflict",
  "code": "SOLD_OUT"
}
```

### 4. Validation failure → `400 VALIDATION_FAILED`

```bash
curl -s -X POST http://localhost:8080/bookings \
  -H 'Content-Type: application/json' \
  -d '{"flightNumber":"AA100","passengerName":""}'
```
```json
{
  "detail": "Request validation failed",
  "instance": "/bookings",
  "status": 400,
  "title": "Bad Request",
  "code": "VALIDATION_FAILED",
  "errors": [
    { "field": "passengerName", "message": "must not be blank" }
  ]
}
```

### 5. Unknown flight → `404 FLIGHT_NOT_FOUND`

```bash
curl -s -X POST http://localhost:8080/bookings \
  -H 'Content-Type: application/json' \
  -d '{"flightNumber":"ZZ999","passengerName":"Cara"}'
```
```json
{
  "detail": "Flight ZZ999 is not registered",
  "instance": "/bookings",
  "status": 404,
  "title": "Not Found",
  "code": "FLIGHT_NOT_FOUND"
}
```

---

## 💥 Demonstrating Bounded Concurrency

Every booking attempt incurs a real, randomized reservation-processing delay
(`booking.reservation-delay-min-ms`/`booking.reservation-delay-max-ms`), and the per-flight
lock has a bounded acquire timeout (`booking.lock-timeout-ms`). Together these make the
busy-vs-success behavior genuinely observable under real concurrent load, not just theoretical.

`scripts/concurrency-demo.sh` registers a small-capacity flight and fires many concurrent
`POST /bookings` requests at it over real HTTP, tallying the `201`/`409`/`429` outcomes.

**Prerequisite:** the app must already be running (`./mvnw spring-boot:run`).

```bash
# capacity=5, attempts=20 (defaults)
./scripts/concurrency-demo.sh

# custom capacity/attempts
./scripts/concurrency-demo.sh 5 30

# lower parallelism to see a mix that includes genuine sold-out (409) outcomes too
PARALLELISM=4 ./scripts/concurrency-demo.sh 5 20
```

Example output:

```
==> Results for flight DEMO1783611961 (capacity 5, 20 attempts):
    201 Created (booked):    5
    409 Conflict (sold out): 2
    429 Too Many (busy):     13

PASS: no overbooking (5 <= 5) and all 20 attempts accounted for.
```

The script exits non-zero if the flight is ever overbooked or any attempt's outcome goes
unaccounted for — so it doubles as an executable correctness check, not just a manual demo. Note
that it does **not** assert `booked == capacity`: under a full-parallelism burst, some attempts
can legitimately be rejected as busy (`429`) before the flight is genuinely sold out, so seats can
go unbooked in a single-shot run without indicating any bug.

---

## 🛠️ Further Improvements (out of scope)

The current scope deliberately favors correctness of the core invariant over breadth. With more time:

- **Richer domain:** multi-seat bookings, passenger manifests, cancellations (which would re-increment `availableSeats`), and booking-retrieval/GET endpoints (explicitly out of scope here).
- **Idempotency:** accept an `Idempotency-Key` on `POST /bookings` so client retries (common after a `429`) don't create duplicate bookings.
- **Containerization:** dockerize the app (multi-stage build → slim JRE image) with a `Dockerfile` and `docker-compose` for one-command startup and reproducible, environment-agnostic deployment.
- **Config validation & tuning:** validate `booking.lock-timeout-ms` at startup and load-test to tune it (too low → spurious `429`s; too high → latency under contention).
- **Observability:** ship logs as JSON (logstash encoder), add Micrometer metrics (bookings/sec, sold-out rate, lock-wait time), and propagate the `correlationId` via distributed tracing.


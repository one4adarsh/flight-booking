## Why

The package layout uses non-standard names (`web/`, `support/`) that obscure standard Spring conventions, and observability is incomplete: only the service layer logs, so a request's flow through filter → controller → service → exception handler cannot be traced end-to-end, and log output is unstructured text rather than machine-queryable JSON. Separately, the per-flight reservation lock's bounded-wait (`FlightBusyException`) behavior is effectively undemonstrable today because the critical section is sub-millisecond, so the 429 path is only reachable via a reflection-based test hack rather than real contention.

## What Changes

- Rename/split packages for standard Spring naming:
  - `support/` → `util/`
  - `web/` → `controller/` (controllers only) + `dto/` (already exists, unchanged)
  - Move `GlobalExceptionHandler` from `web/` into `exception/`
  - Move `CorrelationIdFilter` from `web/` into a new `filter/` package
- Add a `RequestLoggingFilter` (in `filter/`) that logs request start (method, path) and request end (status, duration in ms) for every HTTP request.
- `GlobalExceptionHandler` now logs validation failures and any unmapped exception (previously silent).
- Switch logging output to structured JSON (via a Logback JSON encoder) applied uniformly across all environments (no profile-based split).
- Introduce a fixed, enumerated set of log event names (an enum) used consistently across filter, service, and exception-handler log statements, replacing ad hoc free-text log messages.
- **BREAKING**: `FlightBookingService` gains a mandatory reservation-latency simulation step. Every `book()` call now incurs a randomized delay (uniformly distributed between 500ms and 1000ms) while holding the flight's reservation lock, simulating a realistic downstream inventory-hold call. The delay is injected via a `BookingLatencySimulator` collaborator so it stays swappable (e.g. a no-op implementation for fast, deterministic correctness tests).
- Raise the default `booking.lock-timeout-ms` from `200` to `750` so that, given the new delay range, a genuine mix of successful and busy (`429`) outcomes is observable under contention rather than one outcome dominating.
- Add a runnable shell script (curl + xargs, or similar) that fires many concurrent booking requests at a single flight over real HTTP and reports the booked/sold-out/busy split, demonstrating the no-overbooking guarantee and the bounded-contention behavior end-to-end.
- Split the existing concurrency correctness test so the large-scale (500 attempts) no-overbooking assertion runs with a no-op latency simulator (stays fast/deterministic), and add a new small-scale (2-5 concurrent attempts) test using the real randomized simulator to assert genuine `FlightBusyException`s occur under real timing.

## Capabilities

### New Capabilities
(none — no new externally-observable capability is introduced; the demo script and package layout are implementation/tooling concerns, not new spec requirements)

### Modified Capabilities
- `api-observability`: structured logging changes from ad hoc text messages to enumerated event names emitted as JSON; adds request/response boundary logging (previously only mid-flow service logs existed) and logging of validation/unmapped-exception failures (previously unlogged).
- `flight-booking`: the "Bounded contention handling" requirement changes — booking now always incurs a simulated reservation delay (500-1000ms) before the lock-timeout window is evaluated, and the default lock timeout changes from 200ms to 750ms.

## Impact

- **Affected code**: `service/FlightBookingService`, `web/*` (renamed/relocated to `controller/`, `filter/`, `exception/`), `support/FlightNumbers` (moved to `util/`), `application.properties` (new delay properties, changed timeout default), `pom.xml` (new JSON logging encoder dependency), `logback-spring.xml` (new).
- **Affected tests**: all tests importing moved packages need updated imports; `FlightBookingServiceConcurrencyTest` is split into two tests as described above; new tests for `RequestLoggingFilter` and `GlobalExceptionHandler` logging behavior.
- **API/behavioral impact**: `POST /bookings` latency increases from near-instant to a mandatory 500-1000ms per request; a portion of concurrent requests to the same flight will now genuinely receive `429 FLIGHT_BUSY` under load, which was previously almost unreachable in practice.
- **No persistence, no external dependencies added** beyond a logging encoder library.

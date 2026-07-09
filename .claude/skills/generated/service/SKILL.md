---
name: service
description: "Skill for the Service area of flight-booking. 10 symbols across 7 files."
---

# Service

10 symbols | 7 files | Cohesion: 64%

## When to Use

- Working with code in `src/`
- Understanding how registerFlight, normalize, register work
- Modifying service-related functionality

## Key Files

| File | Symbols |
|------|---------|
| `src/test/java/com/one4adarsh/flightbooking/service/FlightBookingServiceLoggingTest.java` | logsBookingAttemptAndSuccess, logsBookingRejectionReason |
| `src/test/java/com/one4adarsh/flightbooking/service/FlightBookingServiceTest.java` | registerFlightRejectsCaseInsensitiveDuplicate, bookSoldOutFlightThrowsFlightSoldOut |
| `src/test/java/com/one4adarsh/flightbooking/support/FlightNumbersTest.java` | normalizeTrimsAndUppercases, normalizeIsNullSafe |
| `src/main/java/com/one4adarsh/flightbooking/service/FlightBookingService.java` | registerFlight |
| `src/main/java/com/one4adarsh/flightbooking/support/FlightNumbers.java` | normalize |
| `src/main/java/com/one4adarsh/flightbooking/web/FlightController.java` | register |
| `src/test/java/com/one4adarsh/flightbooking/web/GlobalExceptionHandlerTest.java` | flightAlreadyExistsMapsTo409 |

## Entry Points

Start here when exploring this area:

- **`registerFlight`** (Method) — `src/main/java/com/one4adarsh/flightbooking/service/FlightBookingService.java:55`
- **`normalize`** (Method) — `src/main/java/com/one4adarsh/flightbooking/support/FlightNumbers.java:14`
- **`register`** (Method) — `src/main/java/com/one4adarsh/flightbooking/web/FlightController.java:27`

## Key Symbols

| Symbol | Type | File | Line |
|--------|------|------|------|
| `registerFlight` | Method | `src/main/java/com/one4adarsh/flightbooking/service/FlightBookingService.java` | 55 |
| `normalize` | Method | `src/main/java/com/one4adarsh/flightbooking/support/FlightNumbers.java` | 14 |
| `register` | Method | `src/main/java/com/one4adarsh/flightbooking/web/FlightController.java` | 27 |
| `logsBookingAttemptAndSuccess` | Method | `src/test/java/com/one4adarsh/flightbooking/service/FlightBookingServiceLoggingTest.java` | 38 |
| `logsBookingRejectionReason` | Method | `src/test/java/com/one4adarsh/flightbooking/service/FlightBookingServiceLoggingTest.java` | 49 |
| `registerFlightRejectsCaseInsensitiveDuplicate` | Method | `src/test/java/com/one4adarsh/flightbooking/service/FlightBookingServiceTest.java` | 37 |
| `bookSoldOutFlightThrowsFlightSoldOut` | Method | `src/test/java/com/one4adarsh/flightbooking/service/FlightBookingServiceTest.java` | 65 |
| `normalizeTrimsAndUppercases` | Method | `src/test/java/com/one4adarsh/flightbooking/support/FlightNumbersTest.java` | 10 |
| `normalizeIsNullSafe` | Method | `src/test/java/com/one4adarsh/flightbooking/support/FlightNumbersTest.java` | 21 |
| `flightAlreadyExistsMapsTo409` | Method | `src/test/java/com/one4adarsh/flightbooking/web/GlobalExceptionHandlerTest.java` | 66 |

## Execution Flows

| Flow | Type | Steps |
|------|------|-------|
| `Register → GetFlightNumber` | cross_community | 4 |
| `Register → FlightBookingException` | intra_community | 4 |
| `Book → Normalize` | cross_community | 3 |
| `Register → Normalize` | intra_community | 3 |
| `Register → Flight` | intra_community | 3 |

## Connected Areas

| Area | Connections |
|------|-------------|
| Web | 3 calls |
| Repository | 2 calls |

## How to Explore

1. `context({name: "registerFlight"})` — see callers and callees
2. `query({search_query: "service"})` — find related execution flows
3. Read key files listed above for implementation details
4. `explain({target: "<file or symbol>"})` — persisted taint findings (source→sink data flows), when indexed with `--pdg`

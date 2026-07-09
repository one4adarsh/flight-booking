---
name: exception
description: "Skill for the Exception area of flight-booking. 10 symbols across 6 files."
---

# Exception

10 symbols | 6 files | Cohesion: 94%

## When to Use

- Working with code in `src/`
- Understanding how FlightAlreadyExistsException, FlightBookingException, FlightBusyException work
- Modifying exception-related functionality

## Key Files

| File | Symbols |
|------|---------|
| `src/test/java/com/one4adarsh/flightbooking/exception/FlightExceptionsTest.java` | flightAlreadyExistsExceptionExposesCodeAndMessage, flightNotFoundExceptionExposesCodeAndMessage, flightSoldOutExceptionExposesCodeAndMessage, flightBusyExceptionExposesCodeAndMessage |
| `src/main/java/com/one4adarsh/flightbooking/exception/FlightBookingException.java` | FlightBookingException, getCode |
| `src/main/java/com/one4adarsh/flightbooking/exception/FlightAlreadyExistsException.java` | FlightAlreadyExistsException |
| `src/main/java/com/one4adarsh/flightbooking/exception/FlightBusyException.java` | FlightBusyException |
| `src/main/java/com/one4adarsh/flightbooking/exception/FlightNotFoundException.java` | FlightNotFoundException |
| `src/main/java/com/one4adarsh/flightbooking/exception/FlightSoldOutException.java` | FlightSoldOutException |

## Entry Points

Start here when exploring this area:

- **`FlightAlreadyExistsException`** (Class) — `src/main/java/com/one4adarsh/flightbooking/exception/FlightAlreadyExistsException.java:6`
- **`FlightBookingException`** (Class) — `src/main/java/com/one4adarsh/flightbooking/exception/FlightBookingException.java:8`
- **`FlightBusyException`** (Class) — `src/main/java/com/one4adarsh/flightbooking/exception/FlightBusyException.java:7`
- **`FlightNotFoundException`** (Class) — `src/main/java/com/one4adarsh/flightbooking/exception/FlightNotFoundException.java:6`
- **`FlightSoldOutException`** (Class) — `src/main/java/com/one4adarsh/flightbooking/exception/FlightSoldOutException.java:6`

## Key Symbols

| Symbol | Type | File | Line |
|--------|------|------|------|
| `FlightAlreadyExistsException` | Class | `src/main/java/com/one4adarsh/flightbooking/exception/FlightAlreadyExistsException.java` | 6 |
| `FlightBookingException` | Class | `src/main/java/com/one4adarsh/flightbooking/exception/FlightBookingException.java` | 8 |
| `FlightBusyException` | Class | `src/main/java/com/one4adarsh/flightbooking/exception/FlightBusyException.java` | 7 |
| `FlightNotFoundException` | Class | `src/main/java/com/one4adarsh/flightbooking/exception/FlightNotFoundException.java` | 6 |
| `FlightSoldOutException` | Class | `src/main/java/com/one4adarsh/flightbooking/exception/FlightSoldOutException.java` | 6 |
| `getCode` | Method | `src/main/java/com/one4adarsh/flightbooking/exception/FlightBookingException.java` | 17 |
| `flightAlreadyExistsExceptionExposesCodeAndMessage` | Method | `src/test/java/com/one4adarsh/flightbooking/exception/FlightExceptionsTest.java` | 8 |
| `flightNotFoundExceptionExposesCodeAndMessage` | Method | `src/test/java/com/one4adarsh/flightbooking/exception/FlightExceptionsTest.java` | 16 |
| `flightSoldOutExceptionExposesCodeAndMessage` | Method | `src/test/java/com/one4adarsh/flightbooking/exception/FlightExceptionsTest.java` | 24 |
| `flightBusyExceptionExposesCodeAndMessage` | Method | `src/test/java/com/one4adarsh/flightbooking/exception/FlightExceptionsTest.java` | 32 |

## Execution Flows

| Flow | Type | Steps |
|------|------|-------|
| `HandleNotFound → GetCode` | cross_community | 3 |
| `HandleConflict → GetCode` | cross_community | 3 |
| `HandleBusy → GetCode` | cross_community | 3 |

## How to Explore

1. `context({name: "FlightAlreadyExistsException"})` — see callers and callees
2. `query({search_query: "exception"})` — find related execution flows
3. Read key files listed above for implementation details
4. `explain({target: "<file or symbol>"})` — persisted taint findings (source→sink data flows), when indexed with `--pdg`

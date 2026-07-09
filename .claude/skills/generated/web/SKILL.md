---
name: web
description: "Skill for the Web area of flight-booking. 17 symbols across 12 files."
---

# Web

17 symbols | 12 files | Cohesion: 74%

## When to Use

- Working with code in `src/`
- Understanding how CorrelationIdFilter, create, save work
- Modifying web-related functionality

## Key Files

| File | Symbols |
|------|---------|
| `src/main/java/com/one4adarsh/flightbooking/web/GlobalExceptionHandler.java` | handleNotFound, handleConflict, handleBusy, problem |
| `src/test/java/com/one4adarsh/flightbooking/web/GlobalExceptionHandlerTest.java` | flightNotFoundMapsTo404, soldOutMapsTo409, flightBusyMapsTo429 |
| `src/main/java/com/one4adarsh/flightbooking/domain/Booking.java` | create |
| `src/main/java/com/one4adarsh/flightbooking/repository/BookingRepository.java` | save |
| `src/main/java/com/one4adarsh/flightbooking/service/FlightBookingService.java` | book |
| `src/main/java/com/one4adarsh/flightbooking/web/BookingController.java` | book |
| `src/main/java/com/one4adarsh/flightbooking/web/dto/BookingResponse.java` | from |
| `src/test/java/com/one4adarsh/flightbooking/repository/BookingRepositoryTest.java` | saveStoresBookingsAndCountReflectsThem |
| `src/test/java/com/one4adarsh/flightbooking/service/FlightBookingServiceTest.java` | bookUnknownFlightThrowsFlightNotFound |
| `src/test/java/com/one4adarsh/flightbooking/web/BookingControllerTest.java` | bookReturns201AndBodyOnValidRequest |

## Entry Points

Start here when exploring this area:

- **`CorrelationIdFilter`** (Class) — `src/main/java/com/one4adarsh/flightbooking/web/CorrelationIdFilter.java:19`
- **`create`** (Method) — `src/main/java/com/one4adarsh/flightbooking/domain/Booking.java:12`
- **`save`** (Method) — `src/main/java/com/one4adarsh/flightbooking/repository/BookingRepository.java:15`
- **`book`** (Method) — `src/main/java/com/one4adarsh/flightbooking/service/FlightBookingService.java:78`
- **`book`** (Method) — `src/main/java/com/one4adarsh/flightbooking/web/BookingController.java:29`

## Key Symbols

| Symbol | Type | File | Line |
|--------|------|------|------|
| `CorrelationIdFilter` | Class | `src/main/java/com/one4adarsh/flightbooking/web/CorrelationIdFilter.java` | 19 |
| `create` | Method | `src/main/java/com/one4adarsh/flightbooking/domain/Booking.java` | 12 |
| `save` | Method | `src/main/java/com/one4adarsh/flightbooking/repository/BookingRepository.java` | 15 |
| `book` | Method | `src/main/java/com/one4adarsh/flightbooking/service/FlightBookingService.java` | 78 |
| `book` | Method | `src/main/java/com/one4adarsh/flightbooking/web/BookingController.java` | 29 |
| `from` | Method | `src/main/java/com/one4adarsh/flightbooking/web/dto/BookingResponse.java` | 9 |
| `handleNotFound` | Method | `src/main/java/com/one4adarsh/flightbooking/web/GlobalExceptionHandler.java` | 26 |
| `handleConflict` | Method | `src/main/java/com/one4adarsh/flightbooking/web/GlobalExceptionHandler.java` | 31 |
| `handleBusy` | Method | `src/main/java/com/one4adarsh/flightbooking/web/GlobalExceptionHandler.java` | 36 |
| `problem` | Method | `src/main/java/com/one4adarsh/flightbooking/web/GlobalExceptionHandler.java` | 55 |
| `CorrelationIdFilterTest` | Class | `src/test/java/com/one4adarsh/flightbooking/web/CorrelationIdFilterTest.java` | 11 |
| `saveStoresBookingsAndCountReflectsThem` | Method | `src/test/java/com/one4adarsh/flightbooking/repository/BookingRepositoryTest.java` | 9 |
| `bookUnknownFlightThrowsFlightNotFound` | Method | `src/test/java/com/one4adarsh/flightbooking/service/FlightBookingServiceTest.java` | 59 |
| `bookReturns201AndBodyOnValidRequest` | Method | `src/test/java/com/one4adarsh/flightbooking/web/BookingControllerTest.java` | 28 |
| `flightNotFoundMapsTo404` | Method | `src/test/java/com/one4adarsh/flightbooking/web/GlobalExceptionHandlerTest.java` | 30 |
| `soldOutMapsTo409` | Method | `src/test/java/com/one4adarsh/flightbooking/web/GlobalExceptionHandlerTest.java` | 42 |
| `flightBusyMapsTo429` | Method | `src/test/java/com/one4adarsh/flightbooking/web/GlobalExceptionHandlerTest.java` | 54 |

## Execution Flows

| Flow | Type | Steps |
|------|------|-------|
| `Book → Normalize` | cross_community | 3 |
| `Book → FindByFlightNumber` | cross_community | 3 |
| `Book → ReserveOneSeat` | cross_community | 3 |
| `Book → Create` | intra_community | 3 |
| `HandleNotFound → GetCode` | cross_community | 3 |
| `HandleConflict → GetCode` | cross_community | 3 |
| `HandleBusy → GetCode` | cross_community | 3 |

## Connected Areas

| Area | Connections |
|------|-------------|
| Repository | 3 calls |
| Domain | 2 calls |
| Exception | 1 calls |
| Service | 1 calls |

## How to Explore

1. `context({name: "CorrelationIdFilter"})` — see callers and callees
2. `query({search_query: "web"})` — find related execution flows
3. Read key files listed above for implementation details
4. `explain({target: "<file or symbol>"})` — persisted taint findings (source→sink data flows), when indexed with `--pdg`

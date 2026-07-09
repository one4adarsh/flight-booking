---
name: repository
description: "Skill for the Repository area of flight-booking. 18 symbols across 8 files."
---

# Repository

18 symbols | 8 files | Cohesion: 71%

## When to Use

- Working with code in `src/`
- Understanding how BookingRepository, FlightRepository, getFlightNumber work
- Modifying repository-related functionality

## Key Files

| File | Symbols |
|------|---------|
| `src/test/java/com/one4adarsh/flightbooking/repository/FlightRepositoryTest.java` | saveIfAbsentStoresANewFlight, saveIfAbsentRejectsADuplicateKey, findByFlightNumberReturnsEmptyForUnknownFlight, setUp |
| `src/main/java/com/one4adarsh/flightbooking/repository/FlightRepository.java` | saveIfAbsent, findByFlightNumber, FlightRepository |
| `src/test/java/com/one4adarsh/flightbooking/service/FlightBookingServiceTest.java` | registerFlightStoresFlightWithAvailableSeatsEqualToCapacity, bookDecrementsSeatsAndRecordsABooking, setUp |
| `src/main/java/com/one4adarsh/flightbooking/domain/Flight.java` | getFlightNumber, getCapacity |
| `src/main/java/com/one4adarsh/flightbooking/repository/BookingRepository.java` | BookingRepository, count |
| `src/test/java/com/one4adarsh/flightbooking/service/FlightBookingServiceConcurrencyTest.java` | concurrentBookingsNeverExceedCapacity, bookRejectsAsBusyWhenLockCannotBeAcquiredInTime |
| `src/test/java/com/one4adarsh/flightbooking/domain/FlightTest.java` | newFlightStartsWithAvailableSeatsEqualToCapacity |
| `src/test/java/com/one4adarsh/flightbooking/service/FlightBookingServiceLoggingTest.java` | setUp |

## Entry Points

Start here when exploring this area:

- **`BookingRepository`** (Class) — `src/main/java/com/one4adarsh/flightbooking/repository/BookingRepository.java:10`
- **`FlightRepository`** (Class) — `src/main/java/com/one4adarsh/flightbooking/repository/FlightRepository.java:11`
- **`getFlightNumber`** (Method) — `src/main/java/com/one4adarsh/flightbooking/domain/Flight.java:37`
- **`getCapacity`** (Method) — `src/main/java/com/one4adarsh/flightbooking/domain/Flight.java:41`
- **`saveIfAbsent`** (Method) — `src/main/java/com/one4adarsh/flightbooking/repository/FlightRepository.java:21`

## Key Symbols

| Symbol | Type | File | Line |
|--------|------|------|------|
| `BookingRepository` | Class | `src/main/java/com/one4adarsh/flightbooking/repository/BookingRepository.java` | 10 |
| `FlightRepository` | Class | `src/main/java/com/one4adarsh/flightbooking/repository/FlightRepository.java` | 11 |
| `getFlightNumber` | Method | `src/main/java/com/one4adarsh/flightbooking/domain/Flight.java` | 37 |
| `getCapacity` | Method | `src/main/java/com/one4adarsh/flightbooking/domain/Flight.java` | 41 |
| `saveIfAbsent` | Method | `src/main/java/com/one4adarsh/flightbooking/repository/FlightRepository.java` | 21 |
| `findByFlightNumber` | Method | `src/main/java/com/one4adarsh/flightbooking/repository/FlightRepository.java` | 25 |
| `count` | Method | `src/main/java/com/one4adarsh/flightbooking/repository/BookingRepository.java` | 19 |
| `newFlightStartsWithAvailableSeatsEqualToCapacity` | Method | `src/test/java/com/one4adarsh/flightbooking/domain/FlightTest.java` | 8 |
| `saveIfAbsentStoresANewFlight` | Method | `src/test/java/com/one4adarsh/flightbooking/repository/FlightRepositoryTest.java` | 17 |
| `saveIfAbsentRejectsADuplicateKey` | Method | `src/test/java/com/one4adarsh/flightbooking/repository/FlightRepositoryTest.java` | 25 |
| `findByFlightNumberReturnsEmptyForUnknownFlight` | Method | `src/test/java/com/one4adarsh/flightbooking/repository/FlightRepositoryTest.java` | 38 |
| `registerFlightStoresFlightWithAvailableSeatsEqualToCapacity` | Method | `src/test/java/com/one4adarsh/flightbooking/service/FlightBookingServiceTest.java` | 28 |
| `bookDecrementsSeatsAndRecordsABooking` | Method | `src/test/java/com/one4adarsh/flightbooking/service/FlightBookingServiceTest.java` | 45 |
| `setUp` | Method | `src/test/java/com/one4adarsh/flightbooking/repository/FlightRepositoryTest.java` | 12 |
| `concurrentBookingsNeverExceedCapacity` | Method | `src/test/java/com/one4adarsh/flightbooking/service/FlightBookingServiceConcurrencyTest.java` | 24 |
| `bookRejectsAsBusyWhenLockCannotBeAcquiredInTime` | Method | `src/test/java/com/one4adarsh/flightbooking/service/FlightBookingServiceConcurrencyTest.java` | 68 |
| `setUp` | Method | `src/test/java/com/one4adarsh/flightbooking/service/FlightBookingServiceLoggingTest.java` | 24 |
| `setUp` | Method | `src/test/java/com/one4adarsh/flightbooking/service/FlightBookingServiceTest.java` | 21 |

## Execution Flows

| Flow | Type | Steps |
|------|------|-------|
| `Register → GetFlightNumber` | cross_community | 4 |
| `Book → FindByFlightNumber` | cross_community | 3 |

## Connected Areas

| Area | Connections |
|------|-------------|
| Service | 4 calls |
| Web | 3 calls |
| Domain | 2 calls |

## How to Explore

1. `context({name: "BookingRepository"})` — see callers and callees
2. `query({search_query: "repository"})` — find related execution flows
3. Read key files listed above for implementation details
4. `explain({target: "<file or symbol>"})` — persisted taint findings (source→sink data flows), when indexed with `--pdg`

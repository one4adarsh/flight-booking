---
name: domain
description: "Skill for the Domain area of flight-booking. 5 symbols across 2 files."
---

# Domain

5 symbols | 2 files | Cohesion: 75%

## When to Use

- Working with code in `src/`
- Understanding how reserveOneSeat, getAvailableSeats work
- Modifying domain-related functionality

## Key Files

| File | Symbols |
|------|---------|
| `src/test/java/com/one4adarsh/flightbooking/domain/FlightTest.java` | reserveOneSeatDecrementsWhileSeatsRemain, reserveOneSeatReturnsFalseAndDoesNotGoNegativeWhenFull, zeroCapacityFlightCannotBeBooked |
| `src/main/java/com/one4adarsh/flightbooking/domain/Flight.java` | reserveOneSeat, getAvailableSeats |

## Entry Points

Start here when exploring this area:

- **`reserveOneSeat`** (Method) — `src/main/java/com/one4adarsh/flightbooking/domain/Flight.java:29`
- **`getAvailableSeats`** (Method) — `src/main/java/com/one4adarsh/flightbooking/domain/Flight.java:45`

## Key Symbols

| Symbol | Type | File | Line |
|--------|------|------|------|
| `reserveOneSeat` | Method | `src/main/java/com/one4adarsh/flightbooking/domain/Flight.java` | 29 |
| `getAvailableSeats` | Method | `src/main/java/com/one4adarsh/flightbooking/domain/Flight.java` | 45 |
| `reserveOneSeatDecrementsWhileSeatsRemain` | Method | `src/test/java/com/one4adarsh/flightbooking/domain/FlightTest.java` | 16 |
| `reserveOneSeatReturnsFalseAndDoesNotGoNegativeWhenFull` | Method | `src/test/java/com/one4adarsh/flightbooking/domain/FlightTest.java` | 27 |
| `zeroCapacityFlightCannotBeBooked` | Method | `src/test/java/com/one4adarsh/flightbooking/domain/FlightTest.java` | 36 |

## Execution Flows

| Flow | Type | Steps |
|------|------|-------|
| `Book → ReserveOneSeat` | cross_community | 3 |

## How to Explore

1. `context({name: "reserveOneSeat"})` — see callers and callees
2. `query({search_query: "domain"})` — find related execution flows
3. Read key files listed above for implementation details
4. `explain({target: "<file or symbol>"})` — persisted taint findings (source→sink data flows), when indexed with `--pdg`

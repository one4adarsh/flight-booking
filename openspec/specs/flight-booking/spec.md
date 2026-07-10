# Capability: Flight Booking

## Purpose
TBD

## Requirements

### Requirement: Book a seat
The system SHALL provide a `POST /bookings` endpoint that books exactly one seat for one named passenger on an already-registered flight identified by `flightNumber` in the request body. A successful booking SHALL decrement the flight's available seats by one and return an identifier for the booking.

#### Scenario: Successful booking
- **WHEN** a client sends `POST /bookings` with a non-blank `flightNumber` referring to a registered flight that has at least one available seat, and a non-blank `passengerName`
- **THEN** the system decrements the flight's available seats by one
- **AND** creates a booking with a generated booking id
- **AND** responds with `201 Created` and a body containing the booking id, flight number, and passenger name

#### Scenario: Unknown flight
- **WHEN** a client sends `POST /bookings` with a `flightNumber` that is not registered
- **THEN** the system does not create a booking
- **AND** responds with `404 Not Found` and a Problem Details body whose `code` is `FLIGHT_NOT_FOUND`

### Requirement: No overbooking
The system SHALL NOT allow a flight to be booked beyond its capacity. A booking SHALL succeed only while the target flight has at least one available seat; once available seats reach zero, further bookings SHALL be rejected.

#### Scenario: Sold-out flight
- **WHEN** a client sends `POST /bookings` for a registered flight whose available seats are zero
- **THEN** the system does not create a booking
- **AND** responds with `409 Conflict` and a Problem Details body whose `code` is `SOLD_OUT`

#### Scenario: Concurrent bookings never exceed capacity
- **WHEN** more concurrent booking requests than the flight's capacity are submitted simultaneously for the same flight
- **THEN** the number of bookings that succeed with `201 Created` SHALL be exactly equal to the flight's capacity
- **AND** the flight's available seats SHALL be zero afterward
- **AND** every excess request SHALL be rejected without creating a booking

### Requirement: Bounded contention handling
The system SHALL simulate a realistic reservation-processing delay, uniformly distributed between a configured minimum and maximum (default 500ms and 1000ms), while holding a flight's reservation lock during every booking attempt. The system SHALL bound the time a single booking request waits to acquire the per-flight reservation lock via a configured timeout (default 5000ms). When the lock cannot be acquired within the configured timeout, the system SHALL reject the request as transiently busy rather than waiting indefinitely, keeping the sold-out condition distinct from the busy condition.

#### Scenario: Lock acquisition times out
- **WHEN** a booking request cannot acquire the target flight's reservation lock within the configured timeout
- **THEN** the system does not create a booking
- **AND** responds with `429 Too Many Requests` and a Problem Details body whose `code` is `FLIGHT_BUSY`

#### Scenario: Concurrent bookings on one flight produce a genuine busy/success split under real timing
- **WHEN** more than one booking request for the same flight is submitted concurrently, each incurring the simulated reservation delay
- **THEN** at least one request that cannot acquire the lock within the configured timeout is rejected with `429 Too Many Requests` and `code` `FLIGHT_BUSY`
- **AND** requests that do acquire the lock in time proceed to succeed or be rejected per the flight's remaining capacity

#### Scenario: Reservation delay does not affect flight registration
- **WHEN** a client registers a new flight via `POST /flights`
- **THEN** the system does not apply the simulated reservation-processing delay

### Requirement: Booking input validation
The system SHALL reject a booking request whose `flightNumber` or `passengerName` is blank, before performing any flight lookup or reservation.

#### Scenario: Blank passenger name
- **WHEN** a client sends `POST /bookings` with a blank `flightNumber` or a blank `passengerName`
- **THEN** the system does not create a booking
- **AND** responds with `400 Bad Request` and a Problem Details body whose `code` is `VALIDATION_FAILED`

# Capability: Flight Registration

## Purpose
TBD

## Requirements

### Requirement: Register a flight
The system SHALL provide a `POST /flights` endpoint that registers a flight with a unique flight number and a fixed seat capacity. Upon registration the flight's available seats SHALL equal its capacity.

#### Scenario: Successful registration
- **WHEN** a client sends `POST /flights` with a body containing a non-blank `flightNumber` and a positive integer `capacity`
- **THEN** the system creates the flight with available seats equal to `capacity`
- **AND** responds with `201 Created`

#### Scenario: Duplicate flight number
- **WHEN** a client sends `POST /flights` with a `flightNumber` that is already registered
- **THEN** the system does not create a second flight
- **AND** responds with `409 Conflict` and a Problem Details body whose `code` is `FLIGHT_EXISTS`

### Requirement: Flight number normalization
The system SHALL normalize `flightNumber` by trimming surrounding whitespace and converting it to uppercase before storing or comparing it, so that values differing only in case or surrounding whitespace refer to the same flight.

#### Scenario: Case-insensitive duplicate detection
- **WHEN** a flight `AA100` is already registered and a client sends `POST /flights` with `flightNumber` `aa100`
- **THEN** the system treats them as the same flight
- **AND** responds with `409 Conflict` and `code` `FLIGHT_EXISTS`

### Requirement: Registration input validation
The system SHALL reject a registration request whose `flightNumber` is blank or whose `capacity` is missing or not a positive integer, before creating any flight.

#### Scenario: Missing or non-positive capacity
- **WHEN** a client sends `POST /flights` with a blank `flightNumber` or a `capacity` that is null, zero, or negative
- **THEN** the system does not create a flight
- **AND** responds with `400 Bad Request` and a Problem Details body whose `code` is `VALIDATION_FAILED`

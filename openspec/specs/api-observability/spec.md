# Capability: API Observability

## Purpose
TBD

## Requirements

### Requirement: Structured logging of booking actions
The system SHALL emit structured logs for every booking action using SLF4J structured arguments together with MDC context. Each booking attempt, each successful booking, and each rejection SHALL be logged, and log entries SHALL include contextual keys such as a correlation identifier and the flight number.

#### Scenario: Successful booking is logged
- **WHEN** a booking succeeds
- **THEN** the system emits a log entry recording the successful booking with the flight number and correlation identifier as structured context

#### Scenario: Rejected booking is logged
- **WHEN** a booking is rejected because the flight is unknown, sold out, or busy
- **THEN** the system emits a log entry recording the rejection and its reason with the flight number as structured context

### Requirement: Consistent error responses
The system SHALL return errors using RFC 9457 Problem Details, and every error response SHALL include a stable, machine-readable `code` field identifying the error condition. Error responses SHALL be produced by a single centralized exception handler.

#### Scenario: Error body carries a machine-readable code
- **WHEN** any endpoint returns an error status
- **THEN** the response body is a Problem Details document
- **AND** it includes a `code` field whose value identifies the specific error condition

### Requirement: OpenAPI documentation
The system SHALL expose OpenAPI documentation describing the flight registration and booking endpoints, including their request bodies and possible response status codes.

#### Scenario: OpenAPI document is available
- **WHEN** a client requests the OpenAPI documentation endpoint
- **THEN** the system returns an OpenAPI document that describes `POST /flights` and `POST /bookings`

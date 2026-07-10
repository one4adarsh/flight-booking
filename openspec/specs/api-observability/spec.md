# Capability: API Observability

## Purpose
TBD

## Requirements

### Requirement: Structured logging of booking actions
The system SHALL emit structured JSON logs for every booking action using SLF4J structured arguments together with MDC context. Each booking attempt, each successful booking, and each rejection SHALL be logged, and log entries SHALL include contextual keys such as a correlation identifier and the flight number. Every structured log entry SHALL carry an `event` field whose value is drawn from a fixed, enumerated set of event names (not free-text).

#### Scenario: Successful booking is logged
- **WHEN** a booking succeeds
- **THEN** the system emits a JSON log entry with event `BOOKING_CONFIRMED` recording the flight number and correlation identifier as structured context

#### Scenario: Rejected booking is logged
- **WHEN** a booking is rejected because the flight is unknown, sold out, or busy
- **THEN** the system emits a JSON log entry recording the rejection and its reason with the flight number as structured context

#### Scenario: Simulated reservation delay is logged
- **WHEN** the system applies the simulated reservation-processing delay during a booking attempt
- **THEN** the system emits a JSON log entry with event `RESERVATION_DELAY_SIMULATED` recording the sampled delay duration and the flight number

### Requirement: Request/response boundary logging
The system SHALL log the start and end of every incoming HTTP request, independent of which controller or endpoint handles it. The start log SHALL record the HTTP method and path. The end log SHALL record the response status code and the request duration in milliseconds. Both SHALL carry the request's correlation identifier.

#### Scenario: Request start is logged
- **WHEN** an HTTP request is received by the application
- **THEN** the system emits a JSON log entry with event `REQUEST_START` recording the HTTP method, path, and correlation identifier

#### Scenario: Request end is logged
- **WHEN** the application finishes processing an HTTP request
- **THEN** the system emits a JSON log entry with event `REQUEST_END` recording the response status code, the request duration in milliseconds, and the correlation identifier

### Requirement: Consistent error responses
The system SHALL return errors using RFC 9457 Problem Details, and every error response SHALL include a stable, machine-readable `code` field identifying the error condition. Error responses SHALL be produced by a single centralized exception handler. The centralized exception handler SHALL log every validation failure and every unmapped exception it handles.

#### Scenario: Error body carries a machine-readable code
- **WHEN** any endpoint returns an error status
- **THEN** the response body is a Problem Details document
- **AND** it includes a `code` field whose value identifies the specific error condition

#### Scenario: Validation failure is logged
- **WHEN** a request fails `@Valid` validation
- **THEN** the centralized exception handler emits a JSON log entry with event `VALIDATION_FAILED` recording the failing fields

#### Scenario: Unmapped exception is logged
- **WHEN** the centralized exception handler catches an exception with no specific handler
- **THEN** it emits a JSON log entry with event `UNHANDLED_EXCEPTION` recording the exception before returning an error response

### Requirement: OpenAPI documentation
The system SHALL expose OpenAPI documentation describing the flight registration and booking endpoints, including their request bodies and possible response status codes.

#### Scenario: OpenAPI document is available
- **WHEN** a client requests the OpenAPI documentation endpoint
- **THEN** the system returns an OpenAPI document that describes `POST /flights` and `POST /bookings`

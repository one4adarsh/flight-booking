## MODIFIED Requirements

### Requirement: Bounded contention handling
The system SHALL simulate a realistic reservation-processing delay, uniformly distributed between a configured minimum and maximum (default 500ms and 1000ms), while holding a flight's reservation lock during every booking attempt. The system SHALL bound the time a single booking request waits to acquire the per-flight reservation lock via a configured timeout (default 750ms). When the lock cannot be acquired within the configured timeout, the system SHALL reject the request as transiently busy rather than waiting indefinitely, keeping the sold-out condition distinct from the busy condition.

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

## 1. Project setup

- [x] 1.1 Confirm a springdoc-openapi version compatible with the current Spring Boot version and add the dependency to `pom.xml`; if none is available, plan a manual OpenAPI configuration bean instead
- [x] 1.2 Verify the project builds with the existing web + validation starters (`./mvnw compile`)

## 2. Domain and storage

- [x] 2.1 Create the `Flight` domain model with `flightNumber`, `capacity`, and mutable `availableSeats`
- [x] 2.2 Create the `Booking` domain model with generated `bookingId` (UUID), `flightNumber`, and `passengerName`
- [x] 2.3 Implement an in-memory flight repository backed by `ConcurrentHashMap<String, Flight>`
- [x] 2.4 Implement an in-memory booking repository backed by `ConcurrentHashMap`
- [x] 2.5 Add a flight-number normalization helper (trim + uppercase) used by both registration and booking

## 3. Domain exceptions

- [x] 3.1 Add `FlightAlreadyExistsException` (maps to 409 `FLIGHT_EXISTS`)
- [x] 3.2 Add `FlightNotFoundException` (maps to 404 `FLIGHT_NOT_FOUND`)
- [x] 3.3 Add `FlightSoldOutException` (maps to 409 `SOLD_OUT`)
- [x] 3.4 Add `FlightBusyException` (maps to 429 `FLIGHT_BUSY`)

## 4. Service layer

- [ ] 4.1 Implement flight registration: normalize `flightNumber`, reject duplicates, store with `availableSeats = capacity`
- [ ] 4.2 Add a per-flight `ConcurrentHashMap<String, ReentrantLock>` and a configurable lock-acquisition timeout constant
- [ ] 4.3 Implement booking: look up flight (404 if missing), acquire the per-flight lock via `tryLock(timeout)`
- [ ] 4.4 Inside the critical section: reject when `availableSeats == 0` (sold out), otherwise decrement and record the booking
- [ ] 4.5 Reject with busy (429) when the lock is not acquired within the timeout; always release the lock in a `finally` block

## 5. Web layer

- [ ] 5.1 Create `FlightRegistrationRequest` DTO with `@NotBlank flightNumber` and `@NotNull @Positive capacity`
- [ ] 5.2 Create `BookingRequest` DTO with `@NotBlank flightNumber` and `@NotBlank passengerName`
- [ ] 5.3 Create the booking response DTO (`bookingId`, `flightNumber`, `passengerName`)
- [ ] 5.4 Implement `POST /flights` controller returning `201 Created` on success
- [ ] 5.5 Implement `POST /bookings` controller returning `201 Created` on success
- [ ] 5.6 Apply `@Valid` to request bodies so format violations produce validation errors

## 6. Error handling

- [ ] 6.1 Create a `@RestControllerAdvice` mapping each domain exception to an RFC 9457 `ProblemDetail`
- [ ] 6.2 Add a stable machine-readable `code` property to every error response (`FLIGHT_EXISTS`, `FLIGHT_NOT_FOUND`, `SOLD_OUT`, `FLIGHT_BUSY`, `VALIDATION_FAILED`)
- [ ] 6.3 Handle `MethodArgumentNotValidException` → `400` with `code` `VALIDATION_FAILED` and per-field error details

## 7. Structured logging

- [ ] 7.1 Add a request filter that sets a `correlationId` (and clears it afterward) in the MDC
- [ ] 7.2 Log booking attempt, success, and each rejection reason using SLF4J structured arguments including `flightNumber`

## 8. OpenAPI documentation

- [ ] 8.1 Wire up OpenAPI so `POST /flights` and `POST /bookings` appear in the generated document
- [ ] 8.2 Annotate endpoints and DTOs so request bodies and possible response status codes are documented

## 9. Tests

- [ ] 9.1 Unit-test the service: successful registration, duplicate registration, successful booking, sold-out (409), unknown flight (404)
- [ ] 9.2 Web-slice test (`@WebMvcTest`): status codes and Problem Details `code` values, including `@Valid` 400s
- [ ] 9.3 Integration test (`@SpringBootTest`): register, book until full, verify the next booking returns 409
- [ ] 9.4 Concurrency test: fire more concurrent bookings than capacity and assert exactly `capacity` succeed and `availableSeats == 0`
- [ ] 9.5 Best-effort test of the 429 busy path by holding the per-flight lock during a booking attempt

## 10. Verification

- [ ] 10.1 Run the full test suite (`./mvnw test`) and confirm it passes
- [ ] 10.2 Manually verify the OpenAPI document and a happy-path register + book flow

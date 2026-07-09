#!/usr/bin/env bash
#
# Demonstrates and verifies the flight-booking service's bounded-contention behavior: registers
# a single flight with a small capacity, fires many concurrent `POST /bookings` requests at it
# over real HTTP, and tallies the 201 (booked), 409 (sold out), and 429 (busy) outcomes.
#
# Because every booking attempt incurs a real, randomized reservation delay
# (booking.reservation-delay-min-ms/max-ms) and the per-flight lock has a bounded acquire timeout
# (booking.lock-timeout-ms), a genuine mix of 201/429 outcomes is expected once concurrent
# attempts exceed the flight's capacity -- this is not simulated/mocked, it exercises the real
# service over HTTP.
#
# Usage:
#   ./scripts/concurrency-demo.sh [capacity] [attempts]
#
#   capacity  Number of seats on the demo flight (default: 5)
#   attempts  Number of concurrent POST /bookings requests to fire (default: 20)
#
# Environment:
#   BASE_URL     Base URL of the running application (default: http://localhost:8080)
#   PARALLELISM  Max concurrent curl requests (default: same as `attempts`)
#
# Prerequisites:
#   The application must already be running and reachable at BASE_URL, e.g.:
#     ./mvnw spring-boot:run
#
# Exit code:
#   0 if the flight was never overbooked (booked <= capacity) and every attempt is accounted for
#   by exactly one outcome (201/409/429/other); non-zero otherwise. Note that "booked == capacity"
#   is NOT asserted: under heavy concurrency some attempts can legitimately be rejected as busy
#   (429, lock-timeout expired) before the flight is genuinely sold out, so seats can go unbooked
#   in a single-shot burst -- that is expected, correct behavior, not a bug. This makes the script
#   double as an executable correctness check (no-overbooking invariant), not just a manual demo.

set -euo pipefail

BASE_URL="${BASE_URL:-http://localhost:8080}"
CAPACITY="${1:-5}"
ATTEMPTS="${2:-20}"
PARALLELISM="${PARALLELISM:-${ATTEMPTS}}"
FLIGHT_NUMBER="DEMO$(date +%s)"

echo "==> Registering flight ${FLIGHT_NUMBER} with capacity ${CAPACITY} at ${BASE_URL}"
register_status=$(curl -s -o /dev/null -w "%{http_code}" \
  -X POST "${BASE_URL}/flights" \
  -H "Content-Type: application/json" \
  -d "{\"flightNumber\":\"${FLIGHT_NUMBER}\",\"capacity\":${CAPACITY}}")

if [[ "${register_status}" != "201" ]]; then
  echo "ERROR: flight registration failed with HTTP status ${register_status} (is the app running at ${BASE_URL}?)" >&2
  exit 1
fi

echo "==> Firing ${ATTEMPTS} concurrent booking requests (parallelism=${PARALLELISM})"
results_file="$(mktemp)"
trap 'rm -f "${results_file}"' EXIT

seq 1 "${ATTEMPTS}" | xargs -P "${PARALLELISM}" -I{} curl -s -o /dev/null -w "%{http_code}\n" \
  -X POST "${BASE_URL}/bookings" \
  -H "Content-Type: application/json" \
  -d "{\"flightNumber\":\"${FLIGHT_NUMBER}\",\"passengerName\":\"Passenger {}\"}" \
  >> "${results_file}"

booked=$(grep -c "^201$" "${results_file}" || true)
sold_out=$(grep -c "^409$" "${results_file}" || true)
busy=$(grep -c "^429$" "${results_file}" || true)
other=$(grep -vc -E "^(201|409|429)$" "${results_file}" || true)

echo
echo "==> Results for flight ${FLIGHT_NUMBER} (capacity ${CAPACITY}, ${ATTEMPTS} attempts):"
echo "    201 Created (booked):    ${booked}"
echo "    409 Conflict (sold out): ${sold_out}"
echo "    429 Too Many (busy):     ${busy}"
if [[ "${other}" -gt 0 ]]; then
  echo "    other status codes:      ${other}"
fi

# Correctness check: the only invariant guaranteed regardless of timing is that the flight is
# never overbooked (booked <= capacity) and that every attempt is accounted for by exactly one
# outcome. "booked == capacity" is NOT guaranteed here: under heavy concurrency a request can be
# rejected as busy (429, lock-timeout expired) before the flight is genuinely sold out, so seats
# can legitimately go unbooked in a single-shot burst like this one.
failed=0

if [[ "${booked}" -gt "${CAPACITY}" ]]; then
  echo
  echo "FAIL: overbooking detected -- ${booked} bookings exceed capacity ${CAPACITY}" >&2
  failed=1
fi

accounted=$((booked + sold_out + busy + other))
if [[ "${accounted}" -ne "${ATTEMPTS}" ]]; then
  echo
  echo "FAIL: ${accounted} outcomes accounted for, expected ${ATTEMPTS}" >&2
  failed=1
fi

if [[ "${failed}" -ne 0 ]]; then
  exit 1
fi

echo
echo "PASS: no overbooking (${booked} <= ${CAPACITY}) and all ${ATTEMPTS} attempts accounted for."

# D12T1: JUnit Test Suites with Mockito (Hospital Appointment Booking)

Unit tests for the hospital appointment service layer. The database repository and notification gateway are replaced by Mockito mocks.

## Run
Open the folder in IntelliJ (JDK 21).
- One-command run: `./run.sh` (`mvn -B clean test`)
- Tests: `mvn test`, or right-click `src/test/java` > Run All Tests.

## Tests on every push
`.github/workflows/d12t1.yml` runs `mvn -B clean verify` with GitHub Actions on each push and pull request.

## Settings (environment variables)
`BOOKING_MAX_PER_DOCTOR_PER_DAY` (see `.env.example`).

## Design notes
- `AppointmentDbRepository` and `NotificationGateway` are mocked so tests run fast and isolate service rules.
- `AppointmentService` receives a `Clock`, so tests use a fixed timestamp and never depend on the day they run.
- `InOrder` and `verify(..., never())` confirm notifications are never sent on failed bookings or DB errors.

## Input checks and error handling
Rejects null/blank IDs, past appointment times, missing patient/doctor, double booking, daily cap exceeded, and cancelling already-cancelled or completed appointments.

## Edge cases tested
Blank/null/whitespace patient IDs (parameterized), past booking without DB hit, missing patient, missing doctor, slot already booked, daily cap hit, double cancel, cancel completed, and DB failure propagation.

## Security check & trade-offs report
- `docs/SECURITY_CHECK.md`
- `docs/TRADEOFFS_REPORT.md` — trade-offs (speed vs. realism, mock brittleness), limits (no real SQL/concurrency test), and next improvements.

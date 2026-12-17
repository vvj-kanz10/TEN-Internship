# D9T1 - JDK Tooling Setup: Hospital Appointment Booking

A small Maven project (JDK 21) with a main entry point that books an appointment slot.

## Run
- IntelliJ: open the folder, then run `Main`.
- Tests: `mvn test` (or Maven panel > Lifecycle > test).

## Git tracking
Tracked in the shared TEN-Internship repo. `.gitignore` leaves out `target/` and IDE files.
GitHub Actions (`.github/workflows/d9t1.yml`) runs the tests on every push.

## Settings
`src/main/resources/app.properties` holds the hospital name and slots per day.

## Timings
| What | Time |
|---|---|
| Run of `Main` (3 runs) | 22-24 ms |
| Compile + 7 tests (3 runs) | 1.3-1.4 s |

Measured on a 2-core Linux machine with JDK 21, using `javac` and the JUnit console launcher.
`Main` prints its own run time, measured with `System.nanoTime()`. Times vary by machine.

## Design notes
- `AppointmentBook` holds the booking rules; `Main` only wires it up and prints.
- `putIfAbsent` stops a slot being booked twice.
- Bookings are kept in memory, so they reset on each run.

## Input checks and error handling
Blank names, out-of-range slots, double booking and bad settings give a clear error message.

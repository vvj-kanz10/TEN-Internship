# D9T2 - OOP Business Hierarchy: Hospital Appointment Booking

## OOP concepts
- **Inheritance:** `Person` > `Patient`, `Doctor` > `GeneralPhysician`, `Specialist`.
- **Encapsulation:** private fields, checked in constructors.
- **Polymorphism:** `describe()` and `consultationFee()` behave differently by type.
- **Interface:** `Billable` for anything that charges a consultation fee.

## Run
- IntelliJ: open the folder, then run `Main`.
- Tests: `mvn test`. GitHub Actions (`.github/workflows/d9t2.yml`) runs them on every push.

## Settings
`src/main/resources/app.properties` holds the hospital name, slots per day and the number of bookings to time.

## Timings
| What | Time |
|---|---|
| 10,000 bookings (3 runs) | 7-10 ms |
| Compile + 9 tests (3 runs) | 1.5-1.6 s |

Measured on a 2-core Linux machine with JDK 21, using `javac` and the JUnit console launcher.
`Main` times the bookings with `System.nanoTime()`. Times vary by machine.

## Design notes
- `BookingService` keys bookings by doctor and slot, so two doctors can share a slot number.
- Doctor objects are matched by identity; a database version would use IDs.
- Bookings are kept in memory.

## Input checks and error handling
Blank names, ages outside 0-120, missing speciality, bad slots, double booking and bad settings are rejected.

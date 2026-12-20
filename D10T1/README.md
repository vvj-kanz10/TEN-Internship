# D10T1: Collections Framework API (Hospital Appointment Booking)

Custom thread-safe generic repository built with `Map`, `Set`, and sorted `List` views for the Hospital Appointment Booking project.

## Run
Open the folder in IntelliJ (JDK 21).
- One-command run: `./run.sh`
- Tests: `mvn test`, or right-click `src/test/java` > Run All Tests.
- App: run `Main.java` (prints sorted departments, sorted appointments, and run time via `System.nanoTime()`).

## Tests on every push
`.github/workflows/d10t1.yml` runs `mvn -B clean verify` with GitHub Actions on each push and pull request.

## Settings
`config/app.properties` holds the app name, timezone, slot duration, and daily cap per doctor. Environment variables override defaults: `APP_ENV`, `APP_TIMEZONE`, `MAX_APPOINTMENTS_PER_DOCTOR_PER_DAY`, `LOG_LEVEL`. See `.env.example`.

## Timings
| What | Time |
|---|---|
| Run of `Main` (3 runs) | _Run `./run.sh` locally to record_ |
| Compile + tests | _Run `mvn test` locally to record_ |

`Main` prints its own run time measured with `System.nanoTime()`. Complexity summary is in `docs/TIMINGS.md`.

## Design notes
- `InMemoryGenericRepository<T, ID>` uses `HashMap` for O(1) lookup, `LinkedHashSet` for unique IDs, and unmodifiable sorted `List` views.
- `AppointmentRepository` adds a `HashSet` of active slot keys to stop double-booking a doctor, a `Map` doctor index, and a case-insensitive `TreeSet` of departments.
- `ReentrantReadWriteLock` + synchronized mutations keep the store and secondary indexes consistent.
- Bookings live in memory and reset on each run.

## Input checks and error handling
Blank IDs/names, null dates, past booking times, duplicate IDs, slot conflicts, and exceeding the daily doctor cap raise clear exceptions.

## Edge cases tested
Sorted ordering, duplicate ID, double booking the same slot, cancelling frees the slot for rebooking, daily cap exceeded, past timestamp, missing entity, and null/blank inputs.

# Student Attendance Portal: Day 24, JUnit Test Suites and Mockito

A service layer tested with JUnit 5 and Mockito, where database replies are mocked.

## Run (one command)

Needs JDK 21 and Maven 3.8+. `./run.sh` (or `run.bat`) builds, tests and runs.
In IntelliJ: open this folder, then run `com.attendance.Main`.

## What is inside

`AttendanceService` marks attendance and builds a student's summary. Its two repositories are replaced by mocks in the tests, so no database is needed to test the rules.


## Settings

`config/application.properties`. Change values there, not in the code.

## Timings (60,000 records)

Timings are printed on the GitHub Actions run page (Java 21, Linux). Rough figures; they change from machine to machine.

| Step | Time (ms) |
|------|-----------|
| To be filled from the first GitHub Actions run | - |

## Tests

`mvn test`. `AttendanceServiceTest` mocks the repositories; `VolumeTest` runs 60,000 real records. GitHub Actions runs them on every push (`.github/workflows/d24-ci.yml`).

## Notes

See `docs/` for design notes, security check and trade-offs.

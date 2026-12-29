# Student Attendance Portal: Day 21, JDK Tooling Setup

A Maven project on JDK 21 with a simple entry point that records attendance and reports who is below 75%.

## Run (one command)

Needs JDK 21 and Maven 3.8+. `./run.sh` (or `run.bat`) builds, tests and runs.
In IntelliJ: open this folder, then run `com.attendance.Main`.

## Tooling

- IntelliJ IDEA with a Maven project (`pom.xml`), Java 21.
- Git: tracked in the shared TEN-Internship repository. `.gitignore` leaves out `target/`, `.idea/` and `output/`.

## Settings

`config/application.properties`. Change values there, not in the code.

## Timings (45,000 records)

One run on Linux, Java 21. Rough figures; they change from machine to machine.

| Step | Time (ms) |
|------|-----------|
| Save 45,000 records | 63 |
| One student lookup | 1 |
| Find students below 75% | 14 |

## Tests

`mvn test`. `AttendanceRegisterTest` covers percentages, bad input, duplicates, bad settings and 45,000 records. GitHub Actions runs them on every push (`.github/workflows/d21-ci.yml`).

## Notes

See `docs/` for design notes, security check and trade-offs.

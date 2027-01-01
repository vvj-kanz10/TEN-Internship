# Student Attendance Portal: Day 22, Collections Framework API

A generic in-memory repository for attendance, built with `Map`, `Set` and sorted `List`.

## Run (one command)

Needs JDK 21 and Maven 3.8+. `./run.sh` (or `run.bat`) builds, tests and runs.
In IntelliJ: open this folder, then run `com.attendance.Main`.

## What is inside

- `Repository<K, V>`: generic save, find, delete and sorted listing.
- `InMemoryRepository`: a `HashMap` for lookup by id.
- `AttendanceBook`: a `Set` of ids per student and a `TreeMap` by date for range searches.


## Settings

`config/application.properties`. Change values there, not in the code.

## Timings (50,000 records)

One run on Linux, Java 21. Rough figures; they change from machine to machine.

| Step | Time (ms) |
|------|-----------|
| Save 50,000 records | 363 |
| Date range search (7 days) | 13 |
| Find students below 75% | 16 |

## Tests

`mvn test`. `AttendanceBookTest` covers sorting, date ranges, duplicates, delete, bad input, bad settings and 50,000 records. GitHub Actions runs them on every push (`.github/workflows/d22-ci.yml`).

## Notes

See `docs/` for design notes, security check and trade-offs.

# Student Attendance Portal: Day 23, JPA Hibernate SQL Connect

JPA entities, repository interfaces and custom JPQL queries on an H2 relational database.

## Run (one command)

Needs JDK 21 and Maven 3.8+. `./run.sh` (or `run.bat`) builds, tests and runs.
In IntelliJ: open this folder, then run `com.attendance.Main`.

## What is inside

- `Student` and `Attendance` entities (many-to-one, one mark per student per day).
- JPQL queries for a student's percentage, students below a limit and counts by status.


## Settings

`config/application.properties`. Change values there, not in the code.

## Timings (55,000 records)

Timings are printed on the GitHub Actions run page (Java 21, Linux). Rough figures; they change from machine to machine.

| Step | Time (ms) |
|------|-----------|
| To be filled from the first GitHub Actions run | - |

## Tests

`mvn test`. `RepositoryTest` covers the queries, the unique constraint, empty results and 55,000 records. GitHub Actions runs them on every push (`.github/workflows/d23-ci.yml`).

## Notes

See `docs/` for design notes, security check and trade-offs.

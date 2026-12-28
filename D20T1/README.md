# Food Delivery Tracker: Day 20, JUnit Test Suites with Mockito

Service layer tests that mock the database repository with Mockito, plus one volume test on a real H2 database.

## Run (one command)

Needs JDK 21 and Maven 3.8+. `./run.sh` (or `run.bat`) builds, tests and runs.
In IntelliJ: open this folder, then run `com.delivery.Main`.

## Settings

`config/application.properties`. Change values there, not in the code.

## Timings (40,000 records)

One run of `Main` in IntelliJ on Windows, Java 21.0.11. Rough figures.

| Step | Time (ms) |
|------|-----------|
| Save 40,000 orders | 1251 |
| Get one order | 13 |
| Move 1000 orders | 428 |
| Total spent by one customer | 63 |

## Tests

`mvn test`. `OrderServiceTest` mocks the repository (bad input, duplicates, blocked moves, database failure). `VolumeTest` checks 40,000 real rows. GitHub Actions runs them on every push (`.github/workflows/d20-ci.yml`).

## Notes

See `docs/` for design notes, security check and trade-offs.

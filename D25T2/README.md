# Personal Finance Tracker: Day 25, OOP Business Hierarchy

Finance accounts showing inheritance, encapsulation, polymorphism and interfaces.

## Run (one command)

Needs JDK 21 and Maven 3.8+. `./run.sh` (or `run.bat`) builds, tests and runs.
In IntelliJ: open this folder, then run `com.finance.Main`.

## Settings

`config/application.properties`: record count (65000) and monthly budget in paise.

## Timings (65,000 records)

One run on Linux, Java 21. Rough figures; they change from machine to machine. 0 means under 1 ms.

| Step | Time (ms) |
|------|-----------|
| Create 65,000 accounts | 65 |
| One lookup by id | 0 |
| Net worth and interest | 16 |

## Tests

`mvn test`. `HierarchyTest` covers the main rules, bad input, duplicates, edge cases and 65,000 records. GitHub Actions runs them on every push (`.github/workflows/d25-ci.yml`).

## Notes

See `docs/` for design notes, security check and trade-offs.

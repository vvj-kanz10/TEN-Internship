# Personal Finance Tracker: Day 25, JDK Tooling Setup

A Maven project on JDK 21 with a simple entry point that records income and spending and checks a monthly budget.

## Run (one command)

Needs JDK 21 and Maven 3.8+. `./run.sh` (or `run.bat`) builds, tests and runs.
In IntelliJ: open this folder, then run `com.finance.Main`.

## Settings

`config/application.properties`: record count (65000) and monthly budget in paise.

## Timings (65,000 records)

One run on Linux, Java 21. Rough figures; they change from machine to machine. 0 means under 1 ms.

| Step | Time (ms) |
|------|-----------|
| Save 65,000 records | 63 |
| One lookup by id | 0 |
| Balance | 5 |
| Monthly budget check | 21 |

## Tests

`mvn test`. `LedgerTest` covers the main rules, bad input, duplicates, edge cases and 65,000 records. GitHub Actions runs them on every push (`.github/workflows/d25-ci.yml`).

## Notes

See `docs/` for design notes, security check and trade-offs.

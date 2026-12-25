# Food Delivery Tracker: Day 17, JDK Tooling Setup

A Maven project with a Main entry point and Git tracking. Orders are added, moved through statuses and counted.

## Run (one command)

Needs JDK 21 and Maven 3.8+.

```bash
./run.sh     # Linux / macOS / Git Bash
run.bat      # Windows
```

In IntelliJ: open this folder, then run `com.delivery.Main`.

## Settings

`config/application.properties` sets the record count and the highest allowed amount. Bad or missing values stop the app with a clear message.

## Timings (25,000 records)

| Step | Time (ms) |
|------|-----------|
| Add all | 16.76     |
| Update half | 4.89      |
| Count by status | 17.04     |

Each run saves its numbers to `output/timings.txt`.

## Tests

`mvn test` runs 7 tests covering bad input, edge cases and the 25,000-record load. GitHub Actions runs them on every push (`.github/workflows/d17-ci.yml`).

## Notes

See `docs/` for design notes, security check and trade-offs.

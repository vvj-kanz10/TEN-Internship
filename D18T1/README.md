# Food Delivery Tracker: Day 18, Collections Framework API

Custom generic repository built on Map, Set and a sorted List. Orders can be added, moved through statuses, deleted and searched by id, status, customer and amount.

## Run (one command)

Needs JDK 21 and Maven 3.8+.

```bash
./run.sh     # Linux / macOS / Git Bash
run.bat      # Windows
```

In IntelliJ: open this folder, then run `com.delivery.Main`.

## Settings

`config/application.properties` sets the record count and highest allowed amount. Bad or missing values stop the app with a clear message.

## Timings (30,000 records)

One run on a Linux cloud machine, JDK 21. Rough figures.

| Step | Time (ms) |
|------|-----------|
| Add all | 70.28 |
| Look up every id | 2.80 |
| Move 1,000 orders | 12.22 |
| Find by status | 2.39 |
| Find by customer | 0.24 |
| Top 10 by amount | 4.57 |

Each run saves its own numbers to `output/timings.txt`.

## Tests

`mvn test` runs 7 tests covering bad input, edge cases, index updates and 30,000 records. GitHub Actions runs them on every push (`.github/workflows/d18-ci.yml`).

## Notes

See `docs/` for design notes, security check and trade-offs.

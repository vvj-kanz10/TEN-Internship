# Food Delivery Tracker: Day 17, OOP Business Hierarchy

Order is the abstract base class. StandardOrder, ExpressOrder and MemberOrder each set their own delivery fee (inheritance, polymorphism). MemberOrder also implements Discountable (interface). Fields are private and status changes only through moveTo() (encapsulation).

Rules: standard fee 40, free from 500. Express fee 90. Members get 10% off up to 100 and free delivery.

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
| Create | 12.30     |
| Price all | 12.26     |
| Group by type | 11.71     |

Each run saves its numbers to `output/timings.txt`.

## Tests

`mvn test` runs 7 tests covering bad input, edge cases and the 25,000-record load. GitHub Actions runs them on every push (`.github/workflows/d17-ci.yml`).

## Notes

See `docs/` for design notes, security check and trade-offs.

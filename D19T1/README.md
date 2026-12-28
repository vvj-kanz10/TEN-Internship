# Food Delivery Tracker: Day 19, JPA Hibernate SQL Connect

Hibernate entities, repository interfaces and custom JPQL queries on an H2 SQL database.

## Run (one command)

Needs JDK 21 and Maven 3.8+. `./run.sh` (or `run.bat`) builds, tests and runs.
In IntelliJ: open this folder, then run `com.delivery.Main`.

## Settings

`config/application.properties`. Change values there, not in the code.

## Timings (35,000 records)

One run of `Main` in IntelliJ on Windows, Java 21.0.11. Rough figures.

| Step | Time (ms) |
|------|-----------|
| Save 35,000 orders | 1415 |
| Find one by code | 69 |
| Page of PLACED orders | 49 |
| Totals by status | 59 |
| Top 10 customers | 67 |

## Tests

`mvn test`. `RepositoryTest` covers the queries, paging, status rules and bad input on 35,000 rows. GitHub Actions runs them on every push (`.github/workflows/d19-ci.yml`).

## Notes

See `docs/` for design notes, security check and trade-offs.

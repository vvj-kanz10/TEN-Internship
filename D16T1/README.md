# E-commerce Product Catalogue - Day 16 Task 1: JUnit and Mockito

A catalogue service layer with unit tests. The database (repository) is mocked with Mockito. The app itself uses an in-memory H2 database with 20,000 products.

## Run it (one command)
Needs JDK 21 and Maven 3.8+: `run.bat` or `./run.sh`.
In IntelliJ: open `pom.xml` as a project. Tests: Maven panel > Lifecycle > `test`. App: run `com.catalogue.Main`.

## What is tested
Add, find, sell, delete, stock value, bad input, duplicate SKU, database failure, empty catalogue and 20,000 records.

Settings: `application.properties` values can be overridden with `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `SEED_COUNT`.

## Timings (20,000 records)
`TIMING` lines are printed by the app and the tests.

```
TIMING | Total of 20000 mocked records | 2 ms
```

## CI
Every push runs `.github/workflows/d16-ci.yml` at the repo root. Design notes, security check and trade-offs are in `docs/`.

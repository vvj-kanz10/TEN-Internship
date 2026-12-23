# E-commerce Product Catalogue — Day 15 Task 1: JPA Hibernate SQL Connect

Hibernate entities, repository interfaces and custom JPQL queries on a relational database, seeded with 15,000 products.

## Run it (one command)

Needs JDK 21 and Maven 3.8+. `./run.sh` (or `run.bat`) builds, tests and runs.
In IntelliJ: open `pom.xml` as a project, then run `com.catalogue.Main`.

## What is inside

- Entities: `Category` (one) to `Product` (many), with indexes and a unique SKU.
- JPQL: find by SKU, by category, name search, price range, stats per category, bulk restock.
- Input checks in `CatalogueService` and the entity constructors.

## Database

H2 in memory by default. For MySQL set `DB_URL`, `DB_USER`, `DB_PASSWORD`.

## Timings (15,000 records)

The app prints a `TIMING` line for each step.

```
Seed 15000 products   577.0 ms
Find by SKU            25.7 ms
Category page          27.1 ms
Name search            32.5 ms
Price range             9.3 ms
Stats per category     22.7 ms
Bulk restock           46.2 ms
```

## Tests and CI

`mvn test` covers queries, edge cases, bad input and 15,000 records.
Every push runs `.github/workflows/d15-ci.yml` at the repo root.
Design notes, security check and trade-offs are in `docs/`.

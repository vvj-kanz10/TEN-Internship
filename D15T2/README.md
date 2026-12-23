# E-commerce Product Catalogue — Day 15 Task 2: Global Error Handlers

A REST API where every error goes through one `@ControllerAdvice` handler, logged with SLF4J and Logback. Seeded with 15,000 products.

## Run it (one command)

Needs JDK 21 and Maven 3.8+. `./run.sh` (or `run.bat`) builds, tests and starts on port 8080.
In IntelliJ: open `pom.xml` as a project, then run `com.catalogue.Main`.

## API

`GET /api/products?page=0&size=20`, `GET /api/products/{sku}`, `POST /api/products`

```json
{"sku":"NEW-1","name":"Desk Lamp","price":499.00,"stock":5}
```

## Errors

400 bad input, 404 unknown, 405 wrong method, 409 duplicate, 415 wrong content type, 500 unexpected.
Every error has the same JSON shape with a `traceId` that also appears in the log.
Logs go to the console and `logs/catalogue.log` (rolled daily or at 5 MB).

## Timings (15,000 records)

Printed by the app at startup and by the tests (`TIMING` lines).

```
Seed 15000 products    14 ms
```

## Settings, tests, CI

- Settings: `config/application.properties` (port via `PORT`, record count).
- Tests: `mvn test` covers each error type, edge cases and 15,000 records.
- Every push runs `.github/workflows/d15-ci.yml` at the repo root.
- Design notes, security check and trade-offs are in `docs/`.

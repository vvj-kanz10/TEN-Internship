# E-commerce Product Catalogue — Day 14 Task 2: Spring Boot Web REST API

A REST API with query parameters, request validation and CORS, seeded with 10,000 products.

## Run it (one command)

Needs JDK 21 and Maven 3.8+. `./run.sh` (or `run.bat`) builds, tests and starts on port 8080.
In IntelliJ: open `pom.xml` as a project, then run `com.catalogue.Main`.

## API

| Request | Does |
|---|---|
| `GET /api/products?category=Books&q=lamp&minPrice=10&maxPrice=500&sort=price&page=0&size=20` | Search (all parameters optional; sort = id, name, price; size 1-100) |
| `GET /api/products/{id}` | One product, 404 if unknown |
| `POST /api/products` | Create: 201, 400 if invalid, 409 if the id exists |

```json
{"id":"NEW-1","name":"Desk Lamp","category":"Home","price":499.00,"stock":5}
```

## Timings (10,000 records)

Search logic only (no web layer), one cold run on a Linux cloud machine, JDK 21. Rough figures.

| Step | Time |
|---|---|
| Seed 10,000 products | 226 ms |
| First page, sorted by id | 28 ms |
| Filter by category | 2.5 ms |
| Name search | 6 ms |
| First page, sorted by price | 29 ms |

The app logs its own seeding time at startup.

## Settings, tests, CI

- Settings: `config/application.properties` (port, record count, allowed CORS origins).
- Tests: `mvn test`, including validation, edge cases, CORS and 10,000 records.
- Every push runs `.github/workflows/d14-ci.yml` at the repo root.
- Design notes, security check and trade-offs are in `docs/`.

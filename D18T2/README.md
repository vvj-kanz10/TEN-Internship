# Food Delivery Tracker: Day 18, Spring Boot Web REST API

REST API with query parameters, request validation and CORS, seeded with 30,000 orders.

## Run (one command)

Needs JDK 21 and Maven 3.8+. `./run.sh` (or `run.bat`) builds, tests and starts on port 8080.
In IntelliJ: open this folder, then run `com.delivery.Main`.

## API

| Request | Does |
|---|---|
| `GET /api/orders?status=PLACED&customer=Customer 7&minAmount=100&maxAmount=500&sort=amount&direction=desc&page=0&size=20` | Search (all optional; sort = id, amount; size 1-100) |
| `GET /api/orders/{id}` | One order, 404 if unknown |
| `POST /api/orders` | Create: 201, 400 if invalid, 409 if the id exists |
| `PATCH /api/orders/{id}/status` | Move status: 409 if the move is not allowed |

```json
{"id":"NEW-1","customer":"Asha","amount":250}
```

## Settings

`config/application.properties`: port, record count, allowed CORS origins.

## Timings (30,000 records)

One test run on Windows, Java 21. Requests go through MockMvc, so network time is not included.

| Step | Time (ms) |
|------|-----------|
| Seed 30,000 orders | 90 |
| First page, sorted by id | 76 |
| Filter by status | 10 |
| Filter by customer | 9 |
| Sort by amount, descending | 28 |
| One order by id | 7 |

The first request is slower because it includes warm-up.

## Tests

`mvn test` covers validation, edge cases, status rules, CORS and 30,000 records. GitHub Actions runs them on every push (`.github/workflows/d18-ci.yml`).

## Notes

See `docs/` for design notes, security check and trade-offs.
# Food Delivery Tracker: Day 19, Global Error Handlers

A REST API where one @ControllerAdvice class turns every error into clean JSON and logs it with SLF4J/Logback.

## Run (one command)

Needs JDK 21 and Maven 3.8+. `./run.sh` (or `run.bat`) builds, tests and runs.
In IntelliJ: open this folder, then run `com.delivery.Main`.

## API

| Request | Errors |
|---|---|
| `GET /api/orders/{id}` | 404 |
| `POST /api/orders` `{"id":"NEW-1","customer":"Asha","amount":250}` | 400, 409, 415 |
| `PATCH /api/orders/{id}/status` `{"status":"PREPARING"}` | 400, 404, 409 |

## Settings

`config/application.properties`. Change values there, not in the code.

## Timings (35,000 records)

One run of `Main` in IntelliJ on Windows, Java 21.0.11. Rough figures.

| Step | Time (ms) |
|------|-----------|
| Seed 35,000 orders | 46 |

Request timings are printed by `mvn test` (lines starting with `TIMING`).

## Tests

`mvn test`. `ErrorHandlingTest` covers 400, 404, 405, 409, 415 and 500 with 35,000 orders loaded. GitHub Actions runs them on every push (`.github/workflows/d19-ci.yml`).

## Notes

See `docs/` for design notes, security check and trade-offs.

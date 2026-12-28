# Food Delivery Tracker: Day 20, Spring Security JWT

An order API secured with JSON Web Tokens and two roles. Customers see only their own orders; only the admin changes status.

## Run (one command)

Needs JDK 21 and Maven 3.8+. `./run.sh` (or `run.bat`) builds, tests and runs.
In IntelliJ: open this folder, then run `com.delivery.Main`.

## API

| Request | Who |
|---|---|
| `POST /auth/register`, `POST /auth/login` `{"username":"asha","password":"password123"}` | anyone |
| `POST /api/orders` `{"amount":250}` | logged in |
| `GET /api/orders` (first 100 of your own), `GET /api/orders/{id}` | logged in |
| `PATCH /api/orders/{id}/status` `{"status":"PREPARING"}` | admin |

Send `Authorization: Bearer <token>`.

## Settings

`config/application.properties`. Change values there, not in the code.

## Timings (40,000 records)

One run of `Main` in IntelliJ on Windows, Java 21.0.11. Rough figures.

| Step | Time (ms) |
|------|-----------|
| Seed 40,000 orders | 88 |

Request timings are printed by `mvn test` (lines starting with `TIMING`).

## Tests

`mvn test`. `SecurityTest` covers missing and changed tokens, roles, access to other people's orders and bad input with 40,000 orders. GitHub Actions runs them on every push (`.github/workflows/d20-ci.yml`).

## Notes

See `docs/` for design notes, security check and trade-offs.

# D10T2: Spring Boot Web REST API (Hospital Appointment Booking)

Spring Boot Web REST API controller featuring query-parameter filtering, Jakarta Bean Validation, explicit CORS configuration, and one-command run.

## Run
Open the folder in IntelliJ (JDK 21).
- One-command run: `./run.sh` (`mvn -B test spring-boot:run`)
- Tests: `mvn test`, or right-click `src/test/java` > Run All Tests.
- App: run `Main.java` or `mvn spring-boot:run`.

## Tests on every push
`.github/workflows/d10t2.yml` runs `mvn -B clean verify` with GitHub Actions on each push and pull request.

## Settings (environment variables)
`SERVER_PORT` (default `8080`), `CORS_ALLOWED_ORIGINS` (comma-separated, never `*`), `LOG_LEVEL`. See `.env.example`. Spring does not read `.env` files by itself.

## API
| Method | URL | Purpose |
|---|---|---|
| `POST` | `/api/v1/appointments` | Create appointment (validated JSON body) |
| `GET` | `/api/v1/appointments?department=&doctor=&status=&date=&page=0&size=20` | Filter & paginate |
| `GET` | `/api/v1/appointments/{id}` | Fetch by ID |
| `PATCH` | `/api/v1/appointments/{id}/cancel` | Cancel appointment |
| `DELETE` | `/api/v1/appointments/{id}` | Delete appointment |
| `GET` | `/actuator/health` | Health probe |

## Timings
See `docs/TIMINGS.md` (record local p95 latency after running).

## Design notes
- Java records for request/response DTOs decouple the API contract from storage.
- Pagination is bounded (`page >= 0`, `1 <= size <= 100`) to avoid unbounded responses.
- CORS allowed origins are externalized via `CORS_ALLOWED_ORIGINS`.

## Input checks and error handling
Validates patient name length, email format, future `appointmentTime`, and reason length. Missing records return `404`, slot conflicts return `409`, and validation errors return `400` with field details.

## Edge cases tested
Create + filter + cancel flow, invalid email and past timestamp rejection, CORS preflight headers, and missing appointment ID (`404`).

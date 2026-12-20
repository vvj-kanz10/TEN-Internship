# D11T2: Global Error Handlers (Hospital Appointment Booking)

Centralized `@RestControllerAdvice` custom exception handler using SLF4J and Logback (`logback-spring.xml`) with correlation `traceId` logging.

## Run
Open the folder in IntelliJ (JDK 21).
- One-command run: `./run.sh`
- Tests: `mvn test`
- App: run `Main.java` or `mvn spring-boot:run`.

## Tests on every push
`.github/workflows/d11t2.yml` runs `mvn -B clean verify` with GitHub Actions on each push and pull request.

## Settings (environment variables)
`SERVER_PORT` (default `8080`), `LOG_LEVEL` (default `INFO`). See `.env.example`.

## Security check
Full checklist in `docs/SECURITY_CHECK.md`:
- `server.error.include-stacktrace: never` and sanitized 500 fallback prevent leaking stack traces or exception class names.
- Strict input validation rejects malformed JSON and blank fields before business logic runs.

## Design notes
- Single `ApiErrorResponse` record across all 4xx/5xx responses with `timestamp`, `status`, `errorCode`, `message`, `path`, `traceId`, and `fieldErrors`.
- Expected 4xx errors log at `WARN`; unexpected 5xx errors log at `ERROR` with stack trace server-side only.

## Edge cases tested
Missing ID (`404` with `traceId`), validation failures (`400` with `fieldErrors`), malformed JSON (`400`), and duplicate slot conflict (`409`).

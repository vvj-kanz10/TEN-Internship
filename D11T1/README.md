# D11T1: JPA Hibernate SQL Connect (Hospital Appointment Booking)

Hibernate/JPA entities (`Patient`, `Doctor`, `Appointment`), Spring Data repository interfaces, and parameterized custom JPQL queries for relational databases.

## Run
Open the folder in IntelliJ (JDK 21).
- One-command run: `./run.sh` (`mvn -B test spring-boot:run -Dspring-boot.run.profiles=dev`, using H2 in-memory)
- Tests: `mvn test`
- App: run `Main.java` (uses in-memory H2 by default under `dev` profile).

## Tests on every push
`.github/workflows/d11t1.yml` runs `mvn -B clean verify` with GitHub Actions on each push and pull request.

## Settings (environment variables)
`SERVER_PORT`, `SPRING_PROFILES_ACTIVE` (`dev`/`prod`), `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `DDL_AUTO`, `SHOW_SQL`. See `.env.example`.

## Security check
Full checklist in `docs/SECURITY_CHECK.md`:
- No DB passwords in code or `application-prod.yml` (loaded from env vars).
- All custom JPQL queries use bound named parameters (`@Param`) — no string concatenation.
- H2 console disabled (`spring.h2.console.enabled: false`).
- `ddl-auto: validate` in `prod`.

## Design notes
- `appointments` enforces `UNIQUE (doctor_id, scheduled_at)` at the DB level to prevent race-condition double bookings.
- Associations use `FetchType.LAZY` with `JOIN FETCH` in custom JPQL queries and `open-in-view: false`.

## Edge cases tested
Custom JPQL time-window and department queries, slot-booked check (true/false), missing department/email returning empty/false.

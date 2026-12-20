# D12T2: Spring Security Auth with JWT (Hospital Appointment Booking)

The Hospital Appointment Booking API, protected with JSON Web Tokens and three roles: `PATIENT`, `DOCTOR`, and `ADMIN`.

## Run
Open the folder in IntelliJ (JDK 21) and run `Main.java`, or `mvn spring-boot:run`.
- One-command run: `./run.sh`

## Use
1. `POST /api/v1/auth/register` or `POST /api/v1/auth/login` with `{"username":"ananya","password":"StrongPassword123!"}`
2. Login returns `accessToken`. Send it as `Authorization: Bearer <token>`.

## Who can do what
| Method | URL | Allowed |
|---|---|---|
| `POST` | `/api/v1/auth/register`, `/api/v1/auth/login` | anyone (self-register gets `PATIENT`) |
| `GET` | `/api/v1/appointments/doctors` | `PATIENT`, `DOCTOR`, `ADMIN` |
| `POST` | `/api/v1/appointments` | `PATIENT`, `ADMIN` |
| `PATCH` | `/api/v1/appointments/{id}/complete` | `DOCTOR`, `ADMIN` |
| `GET` | `/api/v1/admin/audit` | `ADMIN` |

## Settings (environment variables)
`SERVER_PORT`, `JWT_SECRET` (Base64, >= 256 bits required), `JWT_EXPIRATION_SECONDS` (default `3600`), `CORS_ALLOWED_ORIGINS`. See `.env.example`. Spring does not read `.env` files by itself.

## Tests on every push
`.github/workflows/d12t2.yml` runs `mvn -B clean verify` with GitHub Actions on each push and pull request.

## Design notes
- Passwords are stored as BCrypt hashes (cost 12).
- The server keeps no session (`SessionCreationPolicy.STATELESS`).
- Anything not explicitly permitted is blocked (`anyRequest().authenticated()`).
- Self-registration always assigns `PATIENT` to prevent privilege escalation.
- There is no logout or token refresh yet; a token simply expires (noted in `docs/TRADEOFFS_REPORT.md`).

## Input checks and error handling
`401` means not logged in / invalid token, `403` means wrong role, `400` bad input.

## Edge cases tested
No token (`401`), tampered token (`401`), wrong password (`401`), wrong role (`403` for patient completing or doctor viewing admin audit), self-registration role pinning (`PATIENT`).

## Security check & trade-offs report
- `docs/SECURITY_CHECK.md`
- `docs/TRADEOFFS_REPORT.md` — trade-offs (stateless JWT vs. sessions, HS256 vs. RS256), limits, and next improvements.

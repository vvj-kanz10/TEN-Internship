# D8T2: Spring Security Auth with JWT (Library Management System)

The library API, protected with JSON Web Tokens and two roles: `MEMBER` and `LIBRARIAN`.

## Run
Open the folder in IntelliJ (JDK 21) and run `Main.java`, or `mvn spring-boot:run`.
It uses an in-memory H2 database by default.

The account `librarian` is created at startup. Set `LIBRARIAN_PASSWORD`, or copy the temporary password from the console.

## Use
1. `POST /auth/register` or `POST /auth/login` with `{"username":"anu","password":"password123"}`
2. Login returns a token. Send it as `Authorization: Bearer <token>`.

## Who can do what
| Method | URL | Allowed |
|---|---|---|
| POST | `/auth/register`, `/auth/login` | anyone |
| GET | `/books/{id}`, `/books/search?q=`, `/books/available` | member, librarian |
| POST | `/books` | librarian |
| POST | `/books/{id}/loans` | member (borrows for themselves) |
| POST | `/loans/{id}/return` | the borrower, or librarian |
| GET | `/loans/overdue` | librarian |

## Settings (environment variables)
`SERVER_PORT`, `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `DDL_AUTO`, `SHOW_SQL`, `LOAN_DAYS`,
`JWT_SECRET`, `JWT_EXPIRY_MINUTES`, `LIBRARIAN_PASSWORD`. See `.env.example`.

## Tests on every push
`.github/workflows/d8t2.yml` (repository root) runs `mvn test` with GitHub Actions on each push and pull request.

## Design notes
- Passwords are stored as BCrypt hashes.
- The server keeps no session. The role is read from the database on every request.
- Anything not listed in the security rules is blocked.
- There is no logout or token refresh; a token simply expires.

## Input checks and error handling
401 means not logged in, 403 means not allowed, 400 bad input, 404 missing, 409 conflict.

## Edge cases tested
No token, tampered token, wrong password, same username in capitals, short password, wrong role, returning another member's loan.

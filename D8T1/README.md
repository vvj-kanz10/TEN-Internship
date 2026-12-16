# D8T1: JUnit Test Suites with Mockito (Library Management System)

Unit tests for the library service layer. The database is replaced by Mockito mocks.

## Run
Open the folder in IntelliJ (JDK 21).
- Tests: `mvn test`, or right-click `src/test/java` > Run All Tests.
- App: run `Main.java`. It uses an in-memory H2 database by default.

## Tests on every push
`.github/workflows/d8t1.yml` (repository root) runs `mvn test` with GitHub Actions on each push and pull request.

## Settings (environment variables)
`SERVER_PORT`, `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `DDL_AUTO`, `SHOW_SQL`, `LOAN_DAYS` (default 14).
See `.env.example`. Spring does not read `.env` files by itself.

## API
| Method | URL | Body |
|---|---|---|
| POST | `/books` | `{"isbn":"111","title":"Effective Java","author":"Joshua Bloch","copies":2}` |
| GET | `/books/{id}` | |
| GET | `/books/search?q=java` | |
| GET | `/books/available` | |
| POST | `/books/{id}/loans` | `{"memberName":"Anu"}` |
| POST | `/loans/{id}/return` | |
| GET | `/loans/overdue` | |

## Design notes
- `BookRepository` and `LoanRepository` are mocked, so tests are fast and check only the service rules.
- The service gets a `Clock`, so tests use a fixed date and never depend on the day they run.
- Unit tests do not check the custom JPQL queries or row locking; those need a real database.

## Input checks and error handling
The controller rejects blank or oversized text and copies outside 1-1000. Missing records give 404, conflicts give 409,
and unexpected errors give a 500 without internal details.

## Edge cases tested
Loan days 0 or negative, duplicate ISBN, last copy, no copies left, missing book or loan, double return, database failure.

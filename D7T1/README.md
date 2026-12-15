# D7T1: JPA Hibernate SQL Connect (Library Management System)

Spring Boot app with JPA entities, repository interfaces and custom JPQL queries.

## Run
Open the folder in IntelliJ (JDK 21) and run `Main.java`, or `mvn spring-boot:run`.
It uses an in-memory H2 database by default, so no setup is needed. Data is lost on restart.

## Settings (environment variables)
| Variable | Default | Meaning |
|---|---|---|
| `SERVER_PORT` | 8080 | Port |
| `DB_URL` | in-memory H2 | JDBC URL, for example a MySQL one |
| `DB_USERNAME` | sa | Database user |
| `DB_PASSWORD` | empty | Database password |
| `DDL_AUTO` | update | How Hibernate manages tables |
| `SHOW_SQL` | false | Print SQL |
| `LOAN_DAYS` | 14 | Days before a loan is overdue |

`.env.example` lists sample values for MySQL. Spring does not read `.env` files by itself:
set the variables in IntelliJ (Run > Edit Configurations > Environment variables).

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

## Test
`mvn test`

## Design notes
- `Loan` has a many-to-one link to `Book`. Available copies are calculated from open loans, so there is no counter to get out of sync.
- Borrowing locks the book row, so the last copy cannot be lent twice.
- The secret (database password) is never written in the code.

## Input checks and error handling
Blank or oversized text, copies outside 1-1000, duplicate ISBN, bad JSON, wrong types and unknown ids return a clear 4xx error.

## Edge cases tested
No copies left, double return, `%` in search, due today vs overdue, missing ids.

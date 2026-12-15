# D7T2: Global Error Handlers (Library Management System)

A small library API where `@ControllerAdvice` handles every exception and logs it with SLF4J (Logback).

## Run
Open the folder in IntelliJ (JDK 21) and run `Main.java`, or `mvn spring-boot:run`.

## Settings (environment variables)
| Variable | Default | Meaning |
|---|---|---|
| `SERVER_PORT` | 8080 | Port |
| `LOG_LEVEL` | INFO | Log level for this app |
| `MAX_BOOKS` | 1000 | Most books the library holds |
| `MAX_LOANS_PER_MEMBER` | 3 | Borrow limit |

See `.env.example`. Spring does not read `.env` files by itself: set the variables in IntelliJ
(Run > Edit Configurations > Environment variables). Limits below 1 stop the app at startup.

## API
`POST /books`, `GET /books`, `GET /books/{id}`, `POST /books/{id}/borrow`, `POST /books/{id}/return`

## Error mapping
| Case | Status |
|---|---|
| Invalid fields, bad JSON, wrong type | 400 |
| Unknown book or URL | 404 |
| Wrong HTTP method | 405 |
| Duplicate, library full, borrow limit, wrong borrow state | 409 |
| Anything else | 500, no internal details shown |

## Test
`mvn test`

## Design notes
- Services throw meaningful exceptions; only the handler knows about status codes.
- 4xx errors are logged as warnings, 500 errors with a stack trace.
- Data is in memory and is lost on restart.

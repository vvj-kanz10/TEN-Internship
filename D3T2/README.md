# D3T2 - Global Error Handlers

Spring Boot app with one global exception handler (`@RestControllerAdvice`, which is `@ControllerAdvice` + `@ResponseBody`) that logs with SLF4J/Logback and returns the same clean JSON for every error.

## What's inside

| Part | File | What it does |
|---|---|---|
| Handler | `exception/GlobalExceptionHandler.java` | Catches exceptions from all controllers and builds the response |
| Error shape | `exception/ErrorResponse.java` | The single JSON format used for all errors |
| Custom exceptions | `ResourceNotFoundException`, `DuplicateResourceException` | Thrown by the service, mapped to 404 and 409 |
| Demo API | `controller/BookController.java`, `service/BookService.java` | Simple in-memory books API to trigger the errors |
| Tests | `GlobalExceptionHandlerTest.java` | One test per error type |

## How errors are mapped

| Situation | Status | Log level |
|---|---|---|
| Book not found | 404 | WARN |
| Duplicate book | 409 | WARN |
| Invalid request body (`@Valid`) | 400 + `fieldErrors` | WARN |
| Invalid path/query value (`@Min`, `@NotBlank`) | 400 + `fieldErrors` | WARN |
| Malformed JSON | 400 | WARN |
| Wrong type (e.g. `/books/abc`) | 400 | WARN |
| Missing request param | 400 | WARN |
| Wrong HTTP method | 405 | WARN |
| Anything unexpected | 500 (generic message, no internals leaked) | ERROR with stack trace |

## Run

```
mvn spring-boot:run
```

Try it:
```
curl -i http://localhost:8080/books/999
curl -i -X POST http://localhost:8080/books -H "Content-Type: application/json" -d '{"title":"","author":"","year":5}'
curl -i http://localhost:8080/books/crash
```

Example error response:
```json
{
  "timestamp": "2026-12-11T10:15:30.123Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/books",
  "fieldErrors": {
    "title": "title is required",
    "author": "author is required",
    "year": "year must be 1000 or later"
  }
}
```

## Tests

```
mvn test
```

## Input checks

- `title`, `author` required, title max 120 characters
- `year` required, between 1000 and 2100
- `id` in the URL must be a number and at least 1

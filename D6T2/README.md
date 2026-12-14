# D6T2: Spring Boot Web REST API (Library Management System)

REST API for adding and searching books.

| Method | URL | Purpose |
|---|---|---|
| GET | `/api/books?author=&title=&limit=20` | Search (limit 1-100) |
| GET | `/api/books/{id}` | One book |
| POST | `/api/books` | Add a book: `{"title":"Effective Java","author":"Joshua Bloch","year":2018}` |

## Run
Run `Main.java` in IntelliJ (or `mvn spring-boot:run`), then open http://localhost:8080/api/books

## Test
`mvn test` (or in IntelliJ: right-click `src/test/java` > Run All Tests)

## Design notes
- Controller, request model and error handler are separate classes.
- Data is held in a thread-safe in-memory map and is lost on restart.
- CORS allows only `http://localhost:3000` (change it in `application.properties`).

## Input checks and error handling
Title up to 100 characters, author up to 60, year 1450-2100. Invalid requests return JSON with a 400 or 404 status and are logged. Unexpected errors return 500 without internal details.

## Tests cover
Query search, empty input, very large input, wrong types, missing book and CORS.

# Day 2 Task 2: Spring Boot Web REST API

A small Spring Boot REST API for managing books, with query parameters, input validation, clear error messages, and CORS.

## Tech

- Java 21
- Spring Boot 4.2.0 (Web MVC + Validation)
- Maven

## Endpoints

| Method | URL | What it does |
|---|---|---|
| GET | `/api/books` | List all books |
| GET | `/api/books?author=Kalam&maxPrice=500` | Filter by author and/or max price |
| GET | `/api/books/{id}` | Get one book by ID |
| POST | `/api/books` | Add a new book |

Books are stored in memory, so they reset when the app restarts.

## Input checks

Wrong input returns a clear JSON message with the right status code instead of a long default error.

| Problem | Status | Example response |
|---|---|---|
| Blank title or author, or price not above 0 | 400 | `{"error":"Invalid input","details":{"title":"Title cannot be empty.","price":"Price must be greater than 0."}}` |
| `maxPrice` zero or negative | 400 | `{"error":"maxPrice must be greater than 0, but got: -5.0"}` |
| Wrong type (e.g. `/api/books/abc`) | 400 | `{"error":"'abc' is not a valid value for 'id'."}` |
| Book ID not found | 404 | `{"error":"No book found with ID 99"}` |

## CORS

Only the frontend origins `http://localhost:3000` (React) and `http://localhost:5173` (Vite) can call `/api/**`, and only with GET, POST, PUT, DELETE. Set in `CorsConfig.java`.

## How to run

1. Open the project in IntelliJ IDEA (Java 21)
2. Run `D2T2Application.java`
3. The API starts at `http://localhost:8080`

## Try it (PowerShell)

Add a book:

```
Invoke-RestMethod -Uri http://localhost:8080/api/books -Method Post -ContentType "application/json" -Body '{"title":"Wings of Fire","author":"Kalam","price":350}'
```

Then open `http://localhost:8080/api/books` in a browser.

## Files

- `D2T2Application.java`: starts the app
- `Book.java`: the book model with validation rules
- `BookController.java`: the endpoints
- `GlobalExceptionHandler.java`: turns errors into clear messages
- `CorsConfig.java`: CORS settings
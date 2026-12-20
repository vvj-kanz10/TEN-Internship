# Design Notes — D10T2
- **Records for DTOs**: Immutable request/response contracts decouple the API surface from storage.
- **Query Validation & Bounds**: `page >= 0` and `1 <= size <= 100` protect against unbounded responses.
- **Explicit CORS**: Origins are externalized via `CORS_ALLOWED_ORIGINS` (never wildcard `*` in production).
- **HTTP Status Semantics**: `201 Created`, `200 OK`, `204 No Content`, `400 Bad Request`, `404 Not Found`, `409 Conflict`.

# Design Notes
- Controller (HTTP) -> Service (filter, sort, page) -> Repository (storage).
- `ProductRequest` validates input; `Product` is what gets stored and returned.
- `ConcurrentSkipListMap` keeps ids ordered and is safe for parallel requests.
- Errors come back as `ProblemDetail` JSON.

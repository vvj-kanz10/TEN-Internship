# Design notes
- Controllers only do the happy path; they throw, and `GlobalExceptionHandler` builds the response.
- One `ApiError` record gives clients a single shape to parse.
- Expected errors log at WARN without a stack trace; unexpected ones log at ERROR with it.

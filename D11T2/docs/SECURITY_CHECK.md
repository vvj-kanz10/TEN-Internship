# Security Check — D11T2
- **Stack Trace Leakage**: Disabled via `server.error.include-stacktrace: never` and sanitized 500 fallback in `GlobalExceptionHandler`.
- **Input Validation**: Rejects blank fields, past dates, and malformed JSON before business logic executes.
- **Secrets**: No credentials stored in source or configs.

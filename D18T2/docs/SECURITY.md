# Security check

Manual review:

- Query parameters and request bodies are validated.
- CORS only allows origins listed in the settings.
- Stack traces are not returned.
- Page size is capped at 100.
- No passwords or keys in the repo.

Not covered: no authentication, rate limiting or automated vulnerability scan. Not safe to expose publicly as it is. CORS is a browser rule, not access control.

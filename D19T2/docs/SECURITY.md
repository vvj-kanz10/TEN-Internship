# Security check

Manual review:

- Request bodies are validated.
- Stack traces and internal messages are never returned.
- No passwords or keys in the repo.

Not covered: No login or rate limiting. Do not expose publicly as it is.

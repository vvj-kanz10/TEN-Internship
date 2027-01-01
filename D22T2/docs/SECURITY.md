# Security check

Manual review:

- Every input is validated; bad requests get 400.
- CORS allows one configured origin.
- Stack traces are not returned.
- No passwords or keys in the repo.

Not covered: no login (see D24T2).

# Security check

Manual review:

- All queries use named parameters, so no SQL injection.
- The database enforces one mark per student per day.
- No real database password in the repo.

Not covered: no login or network API.

# Security check

Manual review:

- Bad ids, missing values and future dates are refused before the database is touched.
- Queries are parameterised.
- The database enforces one mark per student per day.
- No passwords or keys in the repo.

Not covered: no login or API.

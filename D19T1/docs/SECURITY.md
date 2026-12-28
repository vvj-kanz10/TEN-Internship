# Security check

Manual review:

- Input is checked in the entities and service.
- JPQL parameters are bound, so input cannot change a query.
- No database password or key in the repo (H2 in memory).

Not covered: No login or API: this task is the data layer only.

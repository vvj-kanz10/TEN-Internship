# Security Check

| Area | Finding | Status |
|---|---|---|
| Input validation | Constructors reject bad values; `ProductValidator` limits id format, name length, price, control characters. | Done |
| Injection | Ids and names never go into SQL, shell or file paths. Hostile ids are rejected (tested in the validator and Task 1 suite). | Done |
| Business-rule abuse | Negative quantity, negative price, over-90% discount, and overselling are all blocked. Without these, a caller could get negative totals or free stock. | Done |
| Integer overflow | `addStock` blocks overflow past `Integer.MAX_VALUE`. | Done |
| Secrets | None in code or config. | OK |
| Dependencies | No runtime dependencies. JUnit is test-only. | OK |
| Config | Rates and limits are range-checked (tax 0-1, money values capped). A bad value stops the app. | Done |
| Error messages | Plain reasons, no stack traces shown to the user. | Done |
| Tampering | Fields are private and final; no setters. Lists returned are unmodifiable. Subclasses are `final`. | Done |
| Concurrency | `removeStock` is not thread-safe. Two threads selling the last item could both succeed. | Known limit |

## Before real production use

- Make stock changes atomic (a database transaction, or `synchronized` / atomic counters) before allowing parallel orders.
- Add authentication and authorisation if exposed as an API.
- Add a dependency scanner when real libraries are introduced.

# D4T1 - JUnit Test Suites with Mockito

A small bank account service with unit tests. The database is mocked with Mockito,
so the tests need no real database.

## Run
- Demo: run `Main` in IntelliJ.
- Tests: right-click `src/test/java` > Run 'All Tests', or `mvn test`.

## Files
| File | Purpose |
|---|---|
| `Account` | Account data |
| `AccountRepository` | Database interface |
| `AccountService` | Business rules: open, deposit, withdraw, transfer |
| `AccountServiceTest` | Unit tests |
| `Main` | Demo with an in-memory repository |

## Design choices
- **Repository is an interface.** The service does not care where data is stored, so tests can swap in a mock.
- **Constructor injection.** The service states what it needs and is easy to test.
- **BigDecimal for money.** `double` gives rounding errors.
- **Immutable record.** An update creates a new `Account`, so tests can compare exact saved values.
- **Check first, save last.** A failed request saves nothing, and tests verify that.

## Input checks
Blank ids or names, zero or negative amounts, duplicate accounts, unknown accounts,
overdrafts and self-transfers are rejected.

## Limitation
A real database would need a transaction around `transfer`, so that both saves
succeed or fail together.

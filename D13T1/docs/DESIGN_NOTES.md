# Design Notes

## Layers (each does one job)

| Package | Job |
|---|---|
| `model` | `Product` — immutable, checks its own basic rules (no blank text, no negative price/stock) |
| `validation` | `ProductValidator` — configurable rules (id format, name length, max price, no control characters) |
| `repo` | `ProductRepository` interface + `InMemoryProductRepository` (stores products, indexes by id and category) |
| `service` | `CatalogueService` — the app's operations: add, bulk load, find, search, total value |
| `config` | `AppConfig` — reads settings from a file outside the code |
| `util` | `DataGenerator` (repeatable fake data), `Stopwatch` (timings) |
| `Main` | Wires everything together, prints timings, returns an exit code |

## Key decisions

- **Price is `BigDecimal`**, never `double`, so money does not drift. Always rounded to 2 decimals.
- **Two layers of checking.** `Product` blocks impossible values. `ProductValidator` blocks values that are valid in general but not allowed in this catalogue (set from config).
- **Bulk load never stops on one bad record.** Bad ones are skipped and reported in `LoadResult`.
- **Repository is an interface**, so a database version can replace the in-memory one without touching the service.
- **Two indexes** (id and category) make those lookups instant. Name search scans everything, which is fine at 5,000.
- **Same seed = same data**, so timings and tests are repeatable.
- **No runtime libraries.** Only JUnit for tests. Less to break, less to patch.

## Edge cases handled

null/blank fields, negative price or stock, zero price/stock (allowed), duplicate ids, ids with odd characters, very long names, control characters, blank search terms, unknown category, missing config file, non-numeric or out-of-range settings, unknown command-line arguments.

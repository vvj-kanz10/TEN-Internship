# E-commerce Product Catalogue — Day 14 Task 1: Collections Framework API

Custom generic repositories built on Map, Set and sorted List, tested with 10,000 products.

## Run it (one command)

Needs JDK 21 and Maven 3.8+. `./run.sh` (or `run.bat` on Windows) builds, tests and runs. Use `--count N` to change the record count.
In IntelliJ: open `pom.xml` as a project, then run `com.catalogue.Main`.

## How the collections are used

| Piece | Collection | Why |
|---|---|---|
| `InMemoryRepository<K, T>` | `TreeMap` (Map) | Find by id, always in id order |
| Category index | `TreeMap` of `LinkedHashSet` (Set) | Fast category lookup, no repeats |
| `findAllSorted(order)` | `ArrayList` (sorted List) | Any sort order, e.g. price |

## Timings (10,000 records)

One cold run on a Linux cloud machine, JDK 21. Rough figures; each run writes its own to `output/timings.txt`.

| Step | Time |
|---|---|
| Generate | 174 ms |
| Load + validate | 113 ms |
| Lookup by id | 0.09 ms |
| Category lookup | 0.8 ms |
| Name search (scans all) | 19 ms |
| Sort all by price | 51 ms |
| Total inventory value | 15 ms |

## Settings, tests, CI

- Settings: `config/application.properties` (override with `-Dcatalogue.config` or `CATALOGUE_CONFIG`).
- Tests: `mvn test`, 32 tests including edge cases and a 10,000-record scale test.
- Every push runs `.github/workflows/d14-ci.yml` at the repo root.
- Design notes, security check and trade-offs are in `docs/`.

Exit codes: `0` ok, `1` bad config or arguments, `2` unexpected failure.

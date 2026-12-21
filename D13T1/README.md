# E-commerce Product Catalogue — Day 13 Task 1: JDK Tooling Setup

A small Java project that proves the tooling works end to end: Maven project, runnable `main`, Git tracking, tests, CI, and a 5,000-record load with timings.

## Run it (one command)

Needs JDK 21 and Maven 3.8+.

```bash
./run.sh            # Linux / macOS / Git Bash
run.bat             # Windows
./run.sh --count 20000   # optional: change the record count
```

That builds, runs all tests, and starts the app. If a test fails, the app does not start.

## Open in IntelliJ

1. File > Open > select this folder (the `pom.xml`).
2. Let IntelliJ import the Maven project. Set Project SDK to JDK 21.
3. Run `com.catalogue.Main` (green arrow next to `main`).

## What it does

- Generates N fake products (default **5,000**), checks each one, and loads them into an in-memory catalogue.
- Looks up by id, by category, by name search, and totals the inventory value.
- Prints timings and saves them to `output/timings.txt`.

## Settings (outside the code)

All settings are in `config/application.properties`. Point to a different file with `-Dcatalogue.config=/path/file` or env `CATALOGUE_CONFIG`. If the file is missing, safe defaults are used. A bad value (like `abc` for a number) stops the app with a clear message and exit code 1.

## Timings (5,000 records)

Measured on a cold JVM (JDK 21), one run each, so treat as rough:

| Step | Time     |
|---|----------|
| Generate 5,000 products | 46.47 ms |
| Load + validate into catalogue | 18.69 ms |
| Lookup by id | 0.108 ms |
| Category lookup | 0.093 ms |
| Name search (scans all 5,000) | 3.503 ms |
| Total inventory value | 2.303 ms |

Whole run is well under a second. A test (`ScaleTest`) fails if loading 5,000 records takes more than 2 seconds. Your own numbers will differ; they are written to `output/timings.txt` every run.

## Tests

`mvn test` runs 32 tests: product rules, input checks, repository, service, config errors, edge cases (null, blank, negative, duplicate ids, oversized names, control characters, injection-style ids), exit codes, and the 5,000-record scale test.

## Tests on every push

`.github/workflows/ci.yml` runs `mvn verify` and the app on every push and pull request.

## Git

```bash
git init
git add .
git commit -m "D13T1: JDK tooling setup"
git remote add origin <your-repo-url>
git push -u origin main
```

## Extra docs

- `docs/DESIGN_NOTES.md` — how it is structured and why
- `docs/SECURITY.md` — security check
- `docs/TRADEOFFS.md` — trade-offs report

## Exit codes

`0` ok, `1` bad config or arguments, `2` unexpected failure.

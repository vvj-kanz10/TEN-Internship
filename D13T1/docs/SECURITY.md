# Security Check

| Area | Finding | Status |
|---|---|---|
| Input validation | Ids limited to `[A-Za-z0-9_-]`, max 32 chars. Names limited in length, control characters rejected. Price capped. | Done |
| Injection | Ids and names are never put into SQL, shell commands, or file paths. Odd ids like `a;DROP TABLE` and `../etc` are rejected (tested). | Done |
| Secrets | No passwords, keys, or tokens in the code or config. | OK |
| Dependencies | Zero runtime dependencies. Only JUnit (test scope), not shipped in the jar. | OK |
| Config | Numbers are range-checked. A bad value stops the app, it does not silently continue. | Done |
| Error messages | Show the reason, never stack traces or internal paths to the user. | Done |
| Data exposure | `getAll`-style methods return unmodifiable copies, so callers cannot change internal state. | Done |
| File writes | Only writes the timings file, to the path from config. Run as a normal user, not admin. | OK |
| Concurrency | Repository is not thread-safe. Fine for a single-threaded app; must be wrapped or replaced before multi-user use. | Known limit |

## Before going to a real production system

- Add authentication and authorisation if this becomes a web API.
- Run a dependency scan (e.g. OWASP Dependency-Check or GitHub Dependabot) once real libraries are added.
- Keep the config file out of Git if it ever holds secrets.

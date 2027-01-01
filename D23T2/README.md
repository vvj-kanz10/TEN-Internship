# Student Attendance Portal: Day 23, Global Error Handlers

One `@ControllerAdvice` class that turns every error into the same safe JSON shape and logs it with SLF4J.

## Run (one command)

Needs JDK 21 and Maven 3.8+. `./run.sh` (or `run.bat`) builds, tests and runs.
In IntelliJ: open this folder, then run `com.attendance.Main`.

## Error format

`{"status":404,"error":"Not Found","message":"No such student: S9999","errorId":"..."}`

| Case | Status |
|---|---|
| invalid or unreadable input | 400 |
| unknown student or URL | 404 |
| wrong method / content type | 405 / 415 |
| already marked | 409 |
| anything unexpected | 500 (details only in the log) |

API: `GET /api/students/{id}/attendance`, `POST /api/students/{id}/attendance` `{"date":"2026-12-31","status":"PRESENT"}`.


## Settings

`config/application.properties`. Change values there, not in the code.

## Timings (55,000 records)

Timings are printed on the GitHub Actions run page (Java 21, Linux). Rough figures; they change from machine to machine.

| Step | Time (ms) |
|------|-----------|
| To be filled from the first GitHub Actions run | - |

## Tests

`mvn test`. `ErrorHandlingTest` covers every row of the table above with 55,000 records. GitHub Actions runs them on every push (`.github/workflows/d23-ci.yml`).

## Notes

See `docs/` for design notes, security check and trade-offs.

# Student Attendance Portal: Day 22, Spring Boot Web REST API

A REST API for attendance with query filters, paging, request validation and CORS for one allowed website.

## Run (one command)

Needs JDK 21 and Maven 3.8+. `./run.sh` (or `run.bat`) builds, tests and runs.
In IntelliJ: open this folder, then run `com.attendance.Main`.

## API

| Request | What it does |
|---|---|
| `GET /api/attendance?studentId=S0001&status=ABSENT&from=2026-12-01&to=2026-12-31&page=0&size=20` | filtered, paged list (all filters optional) |
| `POST /api/attendance` `{"studentId":"S0001","date":"2026-12-31","status":"PRESENT"}` | mark attendance |
| `GET /api/attendance/summary/S0001` | total, present and percentage |


## Settings

`config/application.properties`. Change values there, not in the code.

## Timings (50,000 records)

Timings are printed on the GitHub Actions run page (Java 21, Linux). Rough figures; they change from machine to machine.

| Step | Time (ms) |
|------|-----------|
| To be filled from the first GitHub Actions run | - |

## Tests

`mvn test`. `AttendanceApiTest` covers filters, paging, validation, duplicates and CORS with 50,000 records. GitHub Actions runs them on every push (`.github/workflows/d22-ci.yml`).

## Notes

See `docs/` for design notes, security check and trade-offs.

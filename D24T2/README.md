# Student Attendance Portal: Day 24, Spring Security JWT

An attendance API secured with JSON Web Tokens and three roles: admin, teacher and student.

## Run (one command)

Needs JDK 21 and Maven 3.8+. `./run.sh` (or `run.bat`) builds, tests and runs.
In IntelliJ: open this folder, then run `com.attendance.Main`.

## API

| Request | Who |
|---|---|
| `POST /auth/login` `{"username":"admin","password":"..."}` | anyone |
| `POST /api/users` `{"username":"S0001","password":"password123","role":"STUDENT"}` | admin |
| `POST /api/attendance` `{"studentId":"S0001","date":"2026-12-31","status":"PRESENT"}` | teacher, admin |
| `GET /api/attendance/me` | student (own records only) |
| `GET /api/attendance/{studentId}` | teacher, admin |

Send `Authorization: Bearer <token>`. A student's username is their student id.


## Settings

`config/application.properties`. Change values there, not in the code.

## Timings (60,000 records)

Timings are printed on the GitHub Actions run page (Java 21, Linux). Rough figures; they change from machine to machine.

| Step | Time (ms) |
|------|-----------|
| To be filled from the first GitHub Actions run | - |

## Tests

`mvn test`. `SecurityTest` covers missing and changed tokens, each role, wrong passwords and bad input with 60,000 records. GitHub Actions runs them on every push (`.github/workflows/d24-ci.yml`).

## Notes

See `docs/` for design notes, security check and trade-offs.

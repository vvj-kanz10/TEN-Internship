# Student Attendance Portal: Day 21, OOP Business Hierarchy

Inheritance, encapsulation, polymorphism and interfaces, using attendance eligibility rules.

- Inheritance: `Person` is extended by `Teacher` and `Student`; `Student` by `RegularStudent` and `ScholarshipStudent`.
- Encapsulation: fields are private and change only through checked methods.
- Polymorphism: each student type gives its own `minimumPercentage()` and `role()`.
- Interface: `Student` implements `Reportable`.

## Run (one command)

Needs JDK 21 and Maven 3.8+. `./run.sh` (or `run.bat`) builds, tests and runs.
In IntelliJ: open this folder, then run `com.attendance.Main`.

## Settings

`config/application.properties`. Change values there, not in the code.

## Timings (45,000 records)

One run on Linux, Java 21. Rough figures; they change from machine to machine.

| Step | Time (ms) |
|------|-----------|
| Save 45,000 records | 44 |
| Eligibility check | 3 |
| Build 900 reports | 53 |

## Tests

`mvn test`. `HierarchyTest` covers both student types, the exact-minimum case, no records, bad input, duplicates and 45,000 records. GitHub Actions runs them on every push (`.github/workflows/d21-ci.yml`).

## Notes

See `docs/` for design notes, security check and trade-offs.

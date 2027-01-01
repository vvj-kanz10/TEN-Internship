# Design notes

- The repository is generic; attendance rules live in `AttendanceBook`.
- Two indexes (by student, by date) avoid scanning all records.
- Sorted lists are copies, so callers cannot change stored data.

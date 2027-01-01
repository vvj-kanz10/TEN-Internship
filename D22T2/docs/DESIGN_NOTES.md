# Design notes

- The controller handles HTTP; `AttendanceService` holds the data and rules.
- Records are indexed by student so one student's queries stay fast.
- Page size is capped at 100.

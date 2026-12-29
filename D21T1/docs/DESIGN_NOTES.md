# Design notes

- `Main` only reads settings, runs the steps and prints results.
- `AttendanceRegister` stores records in a map by student, then date, so duplicate checks are quick.
- `AttendanceRecord` rejects bad data when it is created.

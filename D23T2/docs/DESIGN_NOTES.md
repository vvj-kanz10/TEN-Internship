# Design notes

- All error handling is in `GlobalExceptionHandler`; controllers just throw.
- Each error has an `errorId` that matches the log line.
- Client mistakes log as WARN, server faults as ERROR with the stack trace.

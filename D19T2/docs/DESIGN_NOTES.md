# Design notes

Custom exceptions say what went wrong; GlobalExceptionHandler decides the status code. Unexpected errors are logged in full and the caller gets only an errorId. Logs go to output/app.log.

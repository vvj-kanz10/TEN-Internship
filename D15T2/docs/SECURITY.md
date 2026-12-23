# Security check
- 500 responses never include the exception message or stack trace.
- Line breaks are removed from user input before logging, to stop fake log lines.
- Request bodies are validated; page size is capped at 100.
- Log files are size-capped.
- Not covered: no login, so anyone who can reach the port can add products. No dependency scan has been run.

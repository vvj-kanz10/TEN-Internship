# Security Check
| Area | Finding |
|---|---|
| Input | Bean validation on create; query parameters range-checked |
| CORS | Only configured origins, GET and POST. CORS does not stop non-browser clients |
| Errors | No stack traces in responses |
| Secrets | None in code or config |
| Authentication | **None.** Anyone who can reach the server can create products. Add Spring Security before real use |
| Rate limiting | None |

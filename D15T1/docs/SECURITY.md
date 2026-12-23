# Security check
- All queries use bound parameters, so input cannot change the SQL.
- LIKE wildcards in search text are escaped.
- Page size is capped at 100.
- The database password comes from an environment variable, not the code.
- No web server and no H2 console are exposed.
- Not covered: no dependency vulnerability scan has been run.

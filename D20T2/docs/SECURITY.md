# Security check

Manual review:

- Passwords are stored as BCrypt hashes.
- Secret and admin password come from settings or environment variables; blank means random.
- A generated admin password is printed to the console at start: convenient for a demo only.

Not covered: No HTTPS, rate limiting, token revocation or vulnerability scan. Not safe to expose publicly as it is.

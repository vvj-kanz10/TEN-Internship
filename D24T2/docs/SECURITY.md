# Security check

Manual review:

- Passwords are stored as BCrypt hashes.
- Tokens are signed and expire.
- No secret or password is committed; blank settings generate random ones.
- CSRF is off because the token travels in a header, not a cookie.

Not covered: HTTPS, login rate limits and token revocation.

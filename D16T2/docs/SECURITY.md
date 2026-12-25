# Security check
- Passwords are hashed with BCrypt.
- Tokens expire; changed or expired tokens get 401, wrong role gets 403.
- No secrets are stored in the code.
- Not covered: no login rate limit, no HTTPS setup, no token revocation, no dependency scan.

# D4T2 - Spring Security Auth with JWT

A REST API protected with JSON Web Tokens and role-based access.

## Run
Run `Main` in IntelliJ. The server starts on http://localhost:8080.
Tests: right-click `src/test/java` > Run 'All Tests'.

## Endpoints
| Method | Path | Access |
|---|---|---|
| POST | `/api/auth/register` | Anyone |
| POST | `/api/auth/login` | Anyone, returns a token |
| GET | `/api/user/me` | USER or ADMIN |
| GET | `/api/admin/users` | ADMIN only |

## Try it (PowerShell)
```powershell
$body = '{"username":"admin","password":"admin12345"}'
$r = Invoke-RestMethod http://localhost:8080/api/auth/login -Method Post -ContentType application/json -Body $body
Invoke-RestMethod http://localhost:8080/api/admin/users -Headers @{ Authorization = "Bearer $($r.token)" }
```
`admin12345` is a demo-only default. Set the `ADMIN_PASSWORD` environment variable to change it.

## Design choices
- **Stateless JWT.** The server keeps no sessions. Each request carries its own proof.
- **Role read from the user store, not the token.** A role change applies on the next request.
- **A filter as the middleware.** It reads the token once, then the rules in `SecurityConfig` decide access.
- **Deny by default.** A route that is not listed is blocked.
- **BCrypt passwords.** Plain passwords are never stored.
- **401 vs 403.** 401 means not logged in, 403 means logged in without permission.
- **No secret in the code.** `JWT_SECRET` comes from the environment, or a random key is made at startup.
- **In-memory users.** Keeps the task focused on security. Data resets on restart.

## Input checks
Username: 3-20 letters, digits or `_`. Password: 8-64 characters without spaces.
Registration always creates a USER.

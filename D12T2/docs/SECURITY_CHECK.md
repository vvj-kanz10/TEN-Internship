# Security Check — D12T2
- **JWT Secret**: Loaded from `JWT_SECRET` env var; startup fails fast if blank or < 256 bits.
- **Password Hashing**: `BCryptPasswordEncoder(12)`; plaintext passwords are never stored or logged.
- **Default Deny**: `anyRequest().authenticated()` ensures new endpoints are closed by default.
- **Privilege Escalation**: Self-registration ignores client role claims and assigns `PATIENT`.

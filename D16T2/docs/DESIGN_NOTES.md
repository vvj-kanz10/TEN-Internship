# Design notes
- Stateless: each request carries its own token.
- A small filter checks the token; `SecurityConfig` holds all role rules.
- Registering always creates a CUSTOMER.

# Design Notes — D12T2
- **Stateless Filter Chain**: `SessionCreationPolicy.STATELESS` with `JwtAuthenticationFilter` running before `UsernamePasswordAuthenticationFilter`.
- **Defense in Depth**: Route-level RBAC in `SecurityFilterChain` paired with `@PreAuthorize` annotations on controller methods.
- **Least Privilege**: `/api/v1/auth/register` always assigns `Role.PATIENT`; clients cannot self-assign `ADMIN` or `DOCTOR`.

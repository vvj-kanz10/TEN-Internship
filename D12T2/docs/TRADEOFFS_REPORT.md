# Trade-Offs, Limits, and Next Improvements — D12T2

## Trade-Offs
- **Stateless JWT vs. Server Sessions**: JWTs scale horizontally without sticky sessions or DB lookups, but individual tokens cannot be trivially revoked before expiry.
- **Symmetric HS256 vs. Asymmetric RS256**: HS256 is simple for a single service, whereas RS256 allows downstream microservices to verify tokens with a public key without sharing the signing secret.

## Current Limits
- User accounts are held in an in-memory map for standalone portability rather than a persistent SQL table.
- No refresh-token rotation or token revocation list (denylist) is wired yet.
- Rate limiting on `/api/v1/auth/login` is not yet enforced.

## What to Improve Next
1. Persist users in PostgreSQL with Flyway migrations and audit logging.
2. Add short-lived access tokens (15 min) + rotated HttpOnly refresh cookies.
3. Add login rate limiting (e.g., Bucket4j/Redis) and RS256 key rotation via JWKS.

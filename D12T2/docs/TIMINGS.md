# Timings — D12T2
- BCrypt cost 12 intentionally adds ~250–350 ms on login/register to resist brute-force attacks.
- HMAC-SHA256 JWT verification per API request takes < 1 ms without DB session lookups.

# Timings — D10T2
- `POST /api/v1/appointments`: O(n) slot-conflict check over in-memory `ConcurrentHashMap`.
- `GET /api/v1/appointments`: O(n log n) sort + bounded pagination (`size <= 100`).
- Target p95 latency locally: < 15 ms (in-memory store).

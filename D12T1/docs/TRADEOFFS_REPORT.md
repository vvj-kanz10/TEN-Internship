# Trade-Offs, Limits, and Next Improvements — D12T1

## Trade-Offs
- **Speed vs. Realism**: Mocking `AppointmentDbRepository` gives sub-second feedback on every push, at the cost of not testing real SQL constraints, transactions, or JPA mappings.
- **Interaction Verification vs. Refactor Friction**: `InOrder` and `verify(...)` catch accidental duplicate notifications, but can make tests brittle if internal call order legitimately changes.

## Current Limits
- Unit tests do not verify concurrent double-booking across two application threads or PostgreSQL unique-constraint behavior.
- Notification failures after `save(...)` are currently not wrapped in an outbox/retry pattern.

## What to Improve Next
1. Add Testcontainers PostgreSQL integration tests alongside these Mockito unit tests.
2. Introduce JaCoCo coverage thresholds in Maven CI (`>= 85%` line/branch coverage).
3. Implement a transactional outbox for reliable post-booking notifications.

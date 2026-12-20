# Design Notes — D12T1
- **Injected `Clock`**: Keeps time-dependent validation deterministic without `Thread.sleep` or flaky dates.
- **Strict Interaction Checks**: `verify(repository, never()).save(...)` and `verifyNoInteractions(notifications)` guarantee side effects never fire on failed bookings.

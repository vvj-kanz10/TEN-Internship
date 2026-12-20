# Design Notes — D11T2
- **Single Error Contract**: `ApiErrorResponse` keeps responses predictable across 4xx and 5xx errors.
- **SLF4J + Logback**: Structured log pattern includes `[traceId=%X{traceId:-none}]` so clients can report a reference ID without exposing internal stack traces.
- **Log Level Separation**: Domain 4xx errors log at `WARN`; unexpected 5xx exceptions log at `ERROR` with full stack trace server-side only.

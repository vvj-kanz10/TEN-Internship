# Trade-offs

- In-memory data is simple but lost on restart.
- A catch-all handler hides details from callers, so debugging needs the log.
- Logs are a local file; several servers would need central logging.

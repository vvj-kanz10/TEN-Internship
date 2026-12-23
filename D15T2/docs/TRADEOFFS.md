# Trade-offs
- In-memory store: keeps the focus on error handling, but data is lost on restart.
- Paging skips through the map, so late pages cost more. A database would use an indexed query.
- Plain-text logs: easy to read; JSON logs would be better for a log search tool.

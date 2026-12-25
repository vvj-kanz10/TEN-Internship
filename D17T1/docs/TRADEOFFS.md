# Trade-offs

- Map in memory instead of a database: simple and fast, but data is lost on exit.
- Records are immutable: safer, but each status change creates a new object.

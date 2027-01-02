# Trade-offs

- In memory only: simple and fast, but data is lost on exit. A database would be next.
- Balance and budget checks scan every record. Keeping running totals would be faster but adds state to keep in step.

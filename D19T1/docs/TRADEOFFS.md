# Trade-offs

- H2 in memory needs no setup, but data is lost on exit. Another database needs its driver added and the URL changed.
- create-drop is fine for a demo; real data needs migrations.
- Seeding saves everything in one transaction: all or nothing, but uses more memory.

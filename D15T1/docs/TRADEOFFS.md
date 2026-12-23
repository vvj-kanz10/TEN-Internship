# Trade-offs
- H2 by default: zero setup, but data is lost on exit and behaviour can differ from MySQL.
- `ddl-auto=update`: easy for a demo; real systems should use migrations such as Flyway.
- Name search uses `LIKE '%text%'`, which cannot use an index. Fine at 15,000, slow at millions.
- Seeding runs in one transaction: simple, but it holds all entities in memory.

# Design Notes — D11T1
- **Entities & Constraints**: `appointments` enforces `UNIQUE (doctor_id, scheduled_at)` at the database level to guard against race conditions.
- **Lazy Fetching + `JOIN FETCH`**: Associations default to `LAZY`; custom JPQL queries explicitly `JOIN FETCH` to prevent N+1 queries while keeping `open-in-view: false`.
- **Profiles**: `dev` runs H2 in PostgreSQL compatibility mode; `prod` validates schema and reads credentials purely from environment variables.

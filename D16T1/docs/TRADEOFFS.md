# Trade-offs
- Mocked tests are fast but do not check real queries.
- Stock value loads every product; a SUM query would scale better.

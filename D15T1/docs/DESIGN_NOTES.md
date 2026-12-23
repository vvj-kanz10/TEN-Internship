# Design notes
- Layers: repository (queries), service (input checks, transactions), runner (demo and timings).
- Product to Category is lazy; the SKU lookup uses JOIN FETCH to load both in one query.
- Sequence ids with JDBC batch size 50 keep the 15,000 inserts batched.
- Error handling: bad input throws IllegalArgumentException, a missing SKU throws NoSuchElementException, a duplicate SKU is rejected by the database.

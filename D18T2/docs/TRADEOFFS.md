# Trade-offs

- In-memory data: simple, but lost on restart.
- Each search scans and sorts all orders. Fine at 30,000; a database with indexes would suit much larger data.
- Offset paging is simple but results can shift if orders change between pages.

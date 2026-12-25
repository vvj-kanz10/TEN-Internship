# Design notes
- Rules live in `ProductService`, so they can be tested without Spring or a database.
- Errors are thrown as exceptions with clear messages.

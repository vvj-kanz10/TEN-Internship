# Design Notes
- `Identifiable<K>` -> `Repository<K,T>` -> `InMemoryRepository<K,T>` is generic and knows nothing about products.
- `ProductRepository` adds category lookups; `InMemoryProductRepository` keeps the category index in step on add and remove.
- `CatalogueService` validates before storing and skips bad records in bulk loads.
- Lists handed out are read-only so callers cannot change stored data.

# Design Notes — D10T1

## Data Structure Choices
- **`HashMap<ID, T>`**: O(1) average-time lookup, insert, and delete by primary ID.
- **`LinkedHashSet<ID>`**: Enforces ID uniqueness while preserving insertion order for deterministic inspection.
- **`HashSet<String>` (`activeSlotKeys`)**: Prevents double-booking a doctor at the exact same timestamp in O(1) time; keys are released on cancellation.
- **`TreeSet<String>` (`departments`)**: Keeps department names deduplicated and alphabetically sorted (case-insensitive).
- **`List<T>` (unmodifiable sorted copies)**: Prevents callers from mutating internal repository state while supporting custom `Comparator` views.

## Concurrency
- `ReentrantReadWriteLock` allows concurrent readers with serialized writers in `InMemoryGenericRepository`.
- `AppointmentRepository` mutating methods are `synchronized` so the primary store and secondary indexes (`activeSlotKeys`, `doctorToAppointmentIds`) stay consistent.

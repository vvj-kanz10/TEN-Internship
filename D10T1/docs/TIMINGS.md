# Performance & Complexity Timings — D10T1

| Operation | Data Structure | Time Complexity |
|---|---|---|
| `findById` | `HashMap` | O(1) avg |
| `existsById` | `LinkedHashSet` | O(1) avg |
| `save` / `deleteById` | `HashMap` + `LinkedHashSet` | O(1) avg |
| `isSlotTaken` | `HashSet` | O(1) avg |
| `findAllSorted` | `ArrayList` + TimSort | O(n log n) |
| `listDepartments` | `TreeSet` | O(k) copy, O(log k) insert |
| `findByDoctorSorted` | Index `Map` + filter/sort | O(m log m), m = doctor's bookings |

Benchmarking: `App.main` logs elapsed execution time in milliseconds using `System.nanoTime()`.

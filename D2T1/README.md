# Day 2 Task 1: Collections Framework API

A custom generic repository in Java that stores data using a Map, a Set, and a sorted List together.

## What it does

- **Map** (`HashMap`): finds an item fast by its ID
- **Set** (`HashSet`): blocks duplicate items
- **Sorted List** (`ArrayList` + `Collections.sort`): always keeps items in order

The repository is generic, so it works with any type that can be compared (`String`, `Integer`, your own classes that implement `Comparable`).

## Methods

| Method | What it does |
|---|---|
| `add(int id, T item)` | Adds an item after checking the input |
| `findById(int id)` | Returns the item with that ID |
| `remove(int id)` | Removes the item, returns `true` if it existed |
| `getAllSorted()` | Returns all items in sorted order (read-only) |
| `size()` | Returns how many items are stored |

## Input checks

Wrong input shows a clear message instead of crashing silently:

| Problem | Message |
|---|---|
| ID is zero or negative | `ID must be a positive number, but got: -5` |
| Item is null | `Item cannot be empty (null).` |
| ID already used | `An item with ID 1 already exists.` |
| Item already stored | `Duplicate item not allowed: Apple` |
| ID not found | `No item found with ID 99` |

## How to run

1. Open the project in IntelliJ IDEA (Java 21)
2. Run `Main.java`

## Sample output

```
Sorted list: [Apple, Banana, Mango]
Find ID 2: Banana
Size: 3

--- Testing wrong input ---
Error: ID must be a positive number, but got: -5
Error: Item cannot be empty (null).
Error: An item with ID 1 already exists.
Error: Duplicate item not allowed: Apple
Error: No item found with ID 99

Removed ID 1? true
Sorted list after remove: [Banana, Mango]
```

## Files

- `Repository.java`: the generic repository
- `Main.java`: demo that tests good and bad input
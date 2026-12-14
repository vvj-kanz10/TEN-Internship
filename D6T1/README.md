# D6T1: Collections Framework API (Library Management System)

A generic repository used to build a book catalog.

## Run
Open the folder in IntelliJ (JDK 21) and run `Main.java`.

## Test
`mvn test` (or in IntelliJ: right-click `src/test/java` > Run All Tests)

## Design notes
- `Repository<K, T>` is generic and stores items in a `LinkedHashMap` (fast lookup by id).
- A `TreeSet` gives unique authors in alphabetical order, ignoring case.
- Results are returned as a sorted `List` copy, so callers cannot change the store.
- Data is in memory only and is lost when the program stops.

## Input checks and error handling
Empty fields, years outside 1450-2100, non-numeric years, null items and duplicate ids are rejected. `Main` logs a warning and continues.

## Tests cover
Edge cases: empty catalog and empty input, very large data (100,000 books and a 1,000,000 character title), and wrong-type input. Also sorting, lookup and delete.

# D5T2: OOP Business Hierarchy (Library Management System)

Lending books and DVDs, with late fees.

## Run
Open the folder in IntelliJ (JDK 21) and run `Main.java`.

## Test
`mvn test` (or in IntelliJ: right-click `src/test/java` > Run All Tests)

## Design notes
- Encapsulation: `LibraryItem` keeps its fields private; state changes only through `borrow()` and `giveBack()`.
- Inheritance: `Book` and `Dvd` extend `LibraryItem`.
- Polymorphism: each type sets its own daily late fee (Rs 2 and Rs 5).
- Interface: `Borrowable` describes what can be lent.

## Input checks and error handling
Empty fields, duplicate ids, unknown ids, negative days and borrowing twice are all rejected. `LibraryService` logs the reason and returns a failure value instead of crashing.

## Tests cover
Double borrowing, late fees per type, bad returns, unknown ids and invalid items.

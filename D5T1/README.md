# D5T1: JDK Tooling Setup (Library Management System)

A Maven project with a simple entry point that adds books to a library. Tracked with Git; `.gitignore` keeps build and IDE files out.

## Run
Open the folder in IntelliJ (JDK 21) and run `Main.java`.

## Test
`mvn test` (or in IntelliJ: right-click `src/test/java` > Run All Tests)

## Design notes
- `Library` holds the rules, `Main` only runs them, so the rules can be tested alone.
- Maven manages the build and JUnit, targeting Java 21.

## Input checks and error handling
Empty, too long (over 100 characters) and duplicate titles are rejected. `Main` catches the error, logs a warning and carries on.

## Tests cover
Trimming, empty and null titles, long titles, duplicates, and that bad input does not stop the program.

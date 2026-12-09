# OOP Business Hierarchy

Demonstrates inheritance, encapsulation, polymorphism and interfaces using a simple employee payroll model.

## Requirements
- JDK 21
- Maven

## How to run
1. Open this folder in IntelliJ IDEA
2. Run `Main.java`

Or from the terminal:

    mvn compile
    java -cp target/classes Main

## Concepts used
- Interface: `Payable`
- Abstract class: `Employee`
- Inheritance: `Manager`, `Developer`, `Intern`
- Encapsulation: private fields with getters
- Polymorphism: `calculatePay()` behaves differently per employee type

## Output
    Manager: Asha | Pay: 95000.0
    Developer: Ravi | Pay: 65000.0
    Intern: Vishnu | Pay: 15000.0
    Total payroll: 175000.0
# Design notes

- Inheritance: `SavingsAccount`, `CreditCardAccount`, `CashWallet` extend `Account`.
- Encapsulation: the balance is private; only `deposit` and `withdraw` change it.
- Polymorphism: each type sets how low its balance may go; `Portfolio` treats them all as `Account`.
- Interfaces: `Reportable` (all accounts) and `InterestBearing` (savings only).

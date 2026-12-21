# Trade-offs Report

| Choice | Why | What we give up |
|---|---|---|
| Interfaces for abilities (Discountable, Taxable, Shippable) | New types plug in with no pricing changes | A few more small files than one big class tree. |
| `instanceof` checks in `PricingService` | Keeps pricing in one place and the product classes free of pricing code | Not as "pure" as every class pricing itself; Java 17 pattern matching keeps it short. |
| Alternative: each class has its own `finalPrice()` | Very classic polymorphism | Pricing rules scatter over five classes and get hard to audit. |
| Tax and shipping rates in config | Change without recompiling | A typo in config is only caught at start-up (we range-check to limit this). |
| `final` concrete classes | Protects the rules | Cannot extend `Electronics` into `Phone` without removing `final`. |
| Per-product discount percent | Flexible | Cap is 90%; real shops may want campaign-level discounts instead. |
| Grocery has no discount | Matches the sample business rule | A clearance sale on near-expiry food would need `Discountable` added (one line). |
| Category = type() | One source of truth | Cannot have two categories for one product. |
| Not thread-safe stock | Simple and fast | Needs locking or a database before real concurrent use. |
| In-memory only | Fast, no setup | Data lost on exit. |
| Linear scans for totals | Easy to read, ~10-20 ms at 5,000 | Would need caching or incremental totals at millions of records. |

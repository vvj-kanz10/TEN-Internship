# E-commerce Product Catalogue — Day 13 Task 2: OOP Business Hierarchy

Shows **inheritance, encapsulation, polymorphism and interfaces** through a real business model: five product types, each with its own rules for discount, tax and shipping, priced by one shared pricing service.

## Run it (one command)

Needs JDK 21 and Maven 3.8+.

```bash
./run.sh            # Linux / macOS / Git Bash
run.bat             # Windows
./run.sh --count 20000   # optional: change the record count
```

Builds, runs all tests, then starts the app. If a test fails, the app does not start.

## Open in IntelliJ

File > Open > pick this folder (the `pom.xml`), let Maven import, set the SDK to JDK 21, run `com.catalogue.Main`.

## The model

```
Product (abstract)                         Interfaces (capabilities)
├── PhysicalProduct (abstract) : Shippable   Discountable  -> discountPercent()
│   ├── Electronics   : Taxable, Discountable  Taxable       -> taxClass()
│   ├── Clothing      : Taxable, Discountable  Shippable     -> weightKg()
│   └── Grocery       : Taxable   (expiry date, never discounted)
└── DigitalProduct (abstract) : Taxable
    ├── Ebook            : Discountable
    └── SoftwareLicense  (never discounted)
```

| OOP idea | Where to look |
|---|---|
| **Inheritance** | `Product` > `PhysicalProduct` / `DigitalProduct` > concrete types |
| **Encapsulation** | Private fields, validation in constructors, stock changes only via `removeStock` / `addStock` |
| **Polymorphism** | `type()` and `describe()` per class; `stockValueByType()` and `totalCustomerValue()` work on any product |
| **Interfaces** | `Discountable`, `Taxable`, `Shippable`; `PricingService` asks "can you be taxed?" not "what class are you?" |

Business rules (default): tax 18% electronics, 12% clothing, 5% grocery, 18% digital. Shipping 40 + 25 per kg for physical items, free when the subtotal reaches 1000. Digital items never ship.

Price example (from the demo): Ebook 1168.98, 6% discount = 70.14 off, 18% tax = 197.79, no shipping, **total 1296.63**.

## Settings (outside the code)

`config/application.properties` holds record count, limits, tax rates and shipping rules. Use `-Dcatalogue.config=/path/file` or env `CATALOGUE_CONFIG` for another file. Bad values stop the app with a clear message and exit code 1.

## Timings (5,000 mixed records)

Cold JVM, JDK 21, a few runs, so rough:

| Step | Time    |
|---|---------|
| Generate 5,000 mixed products | 58.23 ms |
| Load + validate into catalogue | 16.87 ms |
| Stock value grouped by type | 7.35 ms |
| Price every product (discount + tax + shipping) | 9.31 ms |
| Find expired groceries | 16.188 ms |
| Sell one item (check, price, reduce stock) | 1.281 ms |

`ScaleTest` fails if the 5,000-record workflow takes over 3 seconds. Each run saves its own numbers to `output/timings.txt`.

## Tests

`mvn test` runs 44 tests: hierarchy and interfaces, validation of every subclass field, stock rules, hand-calculated prices (discount, tax, shipping, free-shipping threshold, quantity), service behaviour (failed sale changes nothing), config errors, exit codes, and the scale test. One test adds a brand-new product type to prove the pricing code does not need changing.

## Tests on every push

`.github/workflows/ci.yml` runs `mvn verify` and the app on every push and pull request.

## Git

```bash
git init
git add .
git commit -m "D13T2: OOP business hierarchy"
git remote add origin <your-repo-url>
git push -u origin main
```

## Extra docs

`docs/DESIGN_NOTES.md`, `docs/SECURITY.md`, `docs/TRADEOFFS.md`

## Exit codes

`0` ok, `1` bad config or arguments, `2` unexpected failure.

# Design Notes

## Why this shape

- **Abstract `Product`** holds what every item has (id, name, price, stock) and the rules for them. Nobody can create a plain `Product`.
- **Two middle layers** split on the real business difference: physical items have weight and ship; digital items do not.
- **Interfaces describe abilities, not families.** Grocery is taxable but not discountable. Ebook is discountable but not shippable. A class tree alone could not express that, interfaces can.
- **`PricingService` uses the interfaces.** Add a new product type, say `Furniture implements Taxable, Shippable`, and pricing works with no edits. `PricingTest.newProductTypeWorksWithoutChangingPricingCode` proves it.
- **Concrete classes are `final`.** Stops accidental sub-subclassing that could break pricing rules.
- **Shared `final` methods in `Product`** (getters, equals, stock changes) so no subclass can weaken the rules.

## Encapsulation details

- Fields are private. No setters at all.
- Stock changes only through `removeStock` (rejects 0, negatives, and more than available) and `addStock` (rejects 0 and overflow). A failed change leaves stock untouched.
- In `CatalogueService.sell`, the price is worked out before stock is reduced, so any failure changes nothing.
- Every subclass checks its own fields (warranty 0-120 months, weight above 0 and up to 1000 kg, discount 0-90%, etc.).

## Money

`BigDecimal` everywhere, rounded to 2 decimals (half-up) at each step: discount, then tax on the discounted price, then shipping on the final subtotal.

## Business rules live in config

Tax rates and shipping rules are read from `config/application.properties` into `PricingRules`. Changing a tax rate needs no recompile.

## Reused from Task 1

Config loader, input validator, in-memory repository (works with any `Product` subtype), bulk-load result, stopwatch.

## Edge cases handled

null/blank fields, negative or zero price and stock, zero or oversized weight, discount out of range, missing size or expiry, duplicate ids, odd id characters, long names, control characters, selling more than in stock, selling 0 or negative, unknown id, grocery expiring today (not yet expired), free-shipping threshold exactly met, free (0.00) items that still pay shipping, unknown tax class, missing or bad config values.

# Trade-offs

- A new order type needs one new class and no change to total(), at the cost of more files.
- Money is a double to keep it short; BigDecimal would be right for real payments.

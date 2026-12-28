# Design notes

Customer has many FoodOrders (lazy loaded). OrderService holds the rules and transactions. Queries that need the customer use join fetch to avoid one extra query per row. Inserts are batched.

# Design notes

OrderService depends only on the repository interface, so the rules can be tested without a database. A version column lets JPA insert new rows directly and catches two updates to the same order.

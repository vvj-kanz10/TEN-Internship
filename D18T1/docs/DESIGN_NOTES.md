# Design notes

Repository<K, T> is generic: a HashMap gives lookup by id and a custom SortedList keeps id order.

OrderRepository adds Map<Status, Set> and Map<customer, Set> indexes plus a second SortedList by amount. Every add, update and delete keeps them in step.

Bulk add checks all ids first, then appends and sorts once.

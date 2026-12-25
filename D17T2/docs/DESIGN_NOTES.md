# Design notes

total() lives in the base class. Each subclass supplies only its fee, and discounts are picked up through the interface.

Allowed status path: PLACED, PREPARING, OUT_FOR_DELIVERY, DELIVERED. Cancel is allowed only before it goes out.

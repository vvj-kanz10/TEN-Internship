# Design notes

Orders are kept in a map by id, so lookup and duplicate checks stay fast. Order is a record; a status change replaces it.

Allowed status path: PLACED, PREPARING, OUT_FOR_DELIVERY, DELIVERED. Cancel is allowed only before it goes out.

# Design notes

Controller handles HTTP and validation, OrderService holds the rules, ApiExceptionHandler turns errors into JSON.

Orders are in a ConcurrentHashMap. Status changes use computeIfPresent, so the check and the change happen together.

Search filters, sorts, then returns one page (size 1 to 100).

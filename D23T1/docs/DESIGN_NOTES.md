# Design notes

- Totals and filtering happen in the database, not in Java.
- Seeding inserts in batches of 500 and clears memory as it goes.
- H2 keeps setup to one command; change the datasource in settings for another database.

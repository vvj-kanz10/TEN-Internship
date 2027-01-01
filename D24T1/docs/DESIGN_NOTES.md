# Design notes

- Repositories are passed into the constructor, so tests can mock them.
- A `Clock` is passed in, so date tests give the same result every day.
- One separate test uses a real H2 database for the 60,000 record volume check.

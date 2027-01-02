# Design notes

- `Transaction` is an immutable record and validates itself.
- `Ledger` stores by id in a HashMap, so lookup and duplicate checks are fast.
- Money is whole paise in a long.
- `Settings` reads the config file.

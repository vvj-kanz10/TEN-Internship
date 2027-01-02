# Security check

- No passwords, keys or tokens in the code or config (searched the folder).
- Input is validated; bad settings stop the app with a clear message.
- Money maths uses exact add/subtract where balances change, to catch overflow.
- No network or database access. The only dependency is JUnit, for tests.
- Not covered: user login and encryption, as this is a local demo.

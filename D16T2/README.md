# E-commerce Product Catalogue - Day 16 Task 2: Spring Security JWT

A product REST API protected with JSON Web Tokens and two roles, seeded with 20,000 products.

## Run it (one command)
Needs JDK 21 and Maven 3.8+: `run.bat` or `./run.sh`.
In IntelliJ: open `pom.xml` as a project. Tests: Maven panel > Lifecycle > `test`. App: run `com.catalogue.Main`.

## API
| Request | Who |
|---|---|
| `POST /auth/register`, `POST /auth/login` | anyone |
| `GET /api/products?page=0&size=20`, `GET /api/products/{sku}` | CUSTOMER, ADMIN |
| `POST /api/products`, `DELETE /api/products/{sku}` | ADMIN |

Send the login token as `Authorization: Bearer <token>`.
The admin username is `admin`; set `ADMIN_PASSWORD`, or copy the generated one from the console.
Other settings: `JWT_SECRET`, `JWT_EXPIRY_MINUTES`, `PORT`.

## Timings (20,000 records)
`TIMING` lines are printed by the app and the tests.

```
TIMING | Last page of 20000 through security | 130 ms
```

## CI
Every push runs `.github/workflows/d16-ci.yml` at the repo root. Design notes, security check and trade-offs are in `docs/`.

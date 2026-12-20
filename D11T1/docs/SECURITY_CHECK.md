# Security Check — D11T1

| Area | Check | Status | Notes |
|---|---|---|---|
| Hardcoded Secrets | DB credentials in code/YAML | PASS | `application-prod.yml` reads `${DB_URL}`, `${DB_USERNAME}`, `${DB_PASSWORD}` from environment. |
| SQL Injection | Dynamic query string concat | PASS | All custom JPQL queries use bound named parameters (`@Param`). |
| Debug Exposure | H2 console open in prod | PASS | `spring.h2.console.enabled: false` even in `dev`. |
| Schema Safety | Auto-DDL in prod | PASS | `ddl-auto: validate` in `prod` prevents destructive migrations. |

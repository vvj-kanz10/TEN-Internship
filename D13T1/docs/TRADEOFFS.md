# Trade-offs Report

| Choice | Why | What we give up |
|---|---|---|
| In-memory storage | Simple, very fast, no setup | Data is lost on exit; limited by RAM. Needs a database for real use. |
| Linear scan for name search | Easy to read, ~5 ms at 5,000 records | Gets slow at hundreds of thousands. An index or search engine would fix that. |
| `BigDecimal` for price | Exact money maths | Slightly slower and more verbose than `double`. |
| No external libraries | No dependency risk, tiny jar | Hand-written config reader and validator instead of battle-tested libraries. |
| Bulk load skips bad records | One bad row can't block 4,999 good ones | Caller must check the rejection list. |
| Not thread-safe | Simpler and faster | Cannot be shared between threads as is. |
| Fake data from a seeded generator | Repeatable timings | Not real-world data shapes. |
| Maven only (no Gradle) | One build tool is easier to follow | Gradle users need to translate the `pom.xml`. |
| Java 21 target | Current long-term support release | Needs JDK 21 installed. |

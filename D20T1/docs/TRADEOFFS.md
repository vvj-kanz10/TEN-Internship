# Trade-offs

- Mocks are fast but cannot catch a wrong query; the volume test does not cover the custom total query (the demo run does).
- H2 in memory is simple but not the same as a production database.
- Moving orders one at a time is clear but slow for huge batches.

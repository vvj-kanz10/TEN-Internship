# Trade-offs

- Mock tests are fast but do not prove the queries work, so `VolumeTest` uses H2.
- H2 in memory resets on restart.

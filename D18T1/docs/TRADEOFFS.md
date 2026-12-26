# Trade-offs

- Extra indexes make searches fast but use more memory and must be kept in step.
- SortedList gives cheap reading in order, but inserting one item in the middle shifts elements.
- Not thread-safe: built for a single thread.
- In memory only, so data is lost on exit.

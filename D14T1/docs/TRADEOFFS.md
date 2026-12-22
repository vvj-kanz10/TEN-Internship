# Trade-offs
| Choice | Gain | Cost |
|---|---|---|
| TreeMap over HashMap | Stable id order | O(log n) instead of O(1) |
| Category index | Fast category lookup | Extra memory, must be kept in step |
| Sort on demand | Any order, no upkeep | Sorts all records each call |
| Name search by scanning | Simple | Grows with record count |
| In memory | No setup | Data is lost on exit |

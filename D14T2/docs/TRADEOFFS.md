# Trade-offs
| Choice | Gain | Cost |
|---|---|---|
| In-memory store | No database setup | Data is lost on restart |
| Filter and sort per request | Simple and flexible | Work grows with record count |
| Page size capped at 100 | Small responses | Clients must page |
| Fixed CORS origin list | Unknown sites are blocked | Edit config for a new front end |

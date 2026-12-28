# Design notes

Login returns a signed token. A filter reads it on each request, with no server session. The order owner always comes from the token. Someone else's order returns 404.

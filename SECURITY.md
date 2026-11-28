# Security policy

## Reporting a vulnerability

Please don't open a public issue for security problems. Report them privately
through GitHub's [private vulnerability reporting](https://github.com/estebanl/MinimalPairs/security/advisories/new)
("Report a vulnerability" on the Security tab).

Include what you found, how to reproduce it, and what it affects. You should get
an acknowledgement within a week.

## Scope

- The Minimal Pairs app (Android, iOS and desktop builds from this repository)
- The pronunciation scorer backend in `backend/`

Never commit keys or credentials. The app and scripts read scorer and
speech-generation keys from environment variables only.

# Security

Please report a security problem privately, through **Security > Report a vulnerability** on this repository, and not in a public issue.

- Passwords and security answers are stored as salted PBKDF2-HMAC-SHA512 hashes. Accounts from version 1 are upgraded the next time they sign in.
- Every SQL statement uses parameters.
- Database settings come from environment variables or `cafe.properties`, which Git ignores.
- New accounts are always baristas. Raising someone to manager is done in the database by the shop's owner.
- The demo accounts (`admin`, `barista`) have public passwords. Change them before real use.

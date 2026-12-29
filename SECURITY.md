# Security Policy

## Reporting a Vulnerability
If you discover a security issue (such as credential handling, SQL injection, or authentication bypass), please open a private report or security advisory through GitHub rather than posting exploit details publicly.

## Security Baseline
- Passwords and security-question answers are stored as salted SHA-256 hashes via `PasswordHasher`.
- `JdbcMenuRepository` uses parameterized `PreparedStatement` queries.
- Database connection details are read from environment variables (`CAFE_DB_URL`, `CAFE_DB_USER`, `CAFE_DB_PASSWORD`) — see `.env.example`.
- The default demo account (`admin` / `admin123`) is seeded solely for local offline coursework demos and should be replaced before any shared deployment.

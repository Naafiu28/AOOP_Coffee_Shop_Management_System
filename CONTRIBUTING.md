# Contributing

Thank you for contributing to the **AOOP Coffee Shop Management System**!

## Development Workflow
1. Fork the repository and create a branch from `main`.
2. Make focused changes following existing package boundaries (`model`, `strategy`, `security`, `repository`, `service`).
3. Add or update JUnit 5 tests under `src/test/java/com/naafiu/cafeshop/`.
4. Run `mvn -B test` and ensure CI passes before opening a pull request.

## Code Guidelines
- Keep database access parameterized (`PreparedStatement`) and configured via environment variables (never commit credentials).
- Hash passwords and security answers using `PasswordHasher`.
- Follow Java 17 conventions and clean Javadoc comments on public services and patterns.

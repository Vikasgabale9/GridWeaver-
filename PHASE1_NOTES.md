# GridWeaver – Phase 1 backend foundation changes

## Changes made

- Replaced `null` customer lookup/update results with a `ResourceNotFoundException`.
- Customer deletion now checks existence first and returns HTTP 204 on success.
- Customer creation now returns HTTP 201; request fields are validated. Battery create/update payloads also receive bean validation, and battery/customer path IDs are constrained to positive values.
- Added a consistent `ApiError` response and centralized handling for not-found, duplicate, invalid-credentials, validation, malformed-body, constraint, data-integrity, and unexpected errors.
- Registration duplicate-email errors now return HTTP 409; invalid login credentials return HTTP 401.
- Enforced password input validation and retained BCrypt hashing.
- Made JWT secret and token expiry configurable; startup rejects a JWT secret shorter than 32 bytes.
- Removed HTTP Basic and form login; configured stateless JWT security.
- Made CORS origins configurable.
- Removed hardcoded Kafka bootstrap addresses and made producer/consumer use the configured broker and group ID. Consumer value deserialization no longer trusts message type headers.
- Added validation to regional-balancing input and rejects invalid zone pairs with HTTP 400.
- Added H2 test configuration and service-level tests for customer handling and regional balancing.
- Added `.env.example` with the required local environment variables.

## Required local setup

1. Copy `backend/.env.example` to `backend/.env` (or export the variables in your shell).
2. Set `DB_PASSWORD` to your local MySQL password.
3. Set `JWT_SECRET` to a randomly generated secret of at least 32 bytes.
4. Ensure MySQL and Kafka are running and the `gridweaver` database exists.
5. Run `./mvnw test` from the `backend` directory.

The application does not automatically read `.env` files. Export the variables in the shell or configure your IDE run configuration to load them.

## Verification limitation

The Maven test command was attempted in this environment, but the Maven wrapper could not download its configured Maven distribution from Maven Central because network access failed. The test suite therefore has **not** been confirmed passing. Run it locally with network access before merging these changes.

## Still outside Phase 1

- Full role-based authorization (ADMIN / OPERATOR / VIEWER).
- Authentication for STOMP messages after the WebSocket handshake.
- Kafka retry, dead-letter queue, and delivery guarantees.
- Database migration tooling such as Flyway or Liquibase.
- Telemetry and grid-node modules.

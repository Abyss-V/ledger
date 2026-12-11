# LedgerFlow

LedgerFlow is a Java/Spring Boot backend for managing simulated digital wallets and transferring funds between registered users. It is a personal software engineering project focused on financial consistency, relational data modeling, authentication, and reliable transaction processing.

> **Development status:** Core backend features and the scoped test suite are implemented. The December 11, 2026 archive includes 26 passing tests; deployment is pending. This is an educational backend, not a production payment system. Use synthetic data only; do not expose this development version publicly.

## Features

- Account registration, login and profile management
- Wallet creation and balance retrieval
- Wallet funding and internal funding records
- Transfers between registered users, addressed by username
- Transaction history and individual transaction retrieval
- RSA-signed JWT authentication and BCrypt password hashing
- Input validation, transactional service methods, pessimistic wallet locking and idempotency keys
- PostgreSQL schema migrations managed by Flyway

The scoped service integration tests exercise concurrency, idempotency and transfer rollback against PostgreSQL. They do not establish full HTTP or production correctness. Funding history is persisted internally; there is no separate funding-history HTTP endpoint in the inspected version.

## Technology stack

| Area | Technology |
|---|---|
| Language | Java 25 |
| Application | Spring Boot 4.2.0, Spring MVC |
| Persistence | Spring Data JPA, Hibernate, PostgreSQL 16 |
| Migrations | Flyway |
| Security | Spring Security, OAuth2 Resource Server, RSA JWT, BCrypt |
| Testing | JUnit Jupiter, Mockito, Spring Boot Test, Testcontainers (PostgreSQL 16) |
| Build / local database | Maven Wrapper, Docker Compose |

## Architecture

The backend is a modular monolith organized by domain: authentication, user, wallet and transaction. HTTP controllers delegate to services, which implement business rules and use repositories to access PostgreSQL. Spring Security handles bearer-token authentication. Flyway owns schema evolution; Hibernate validates the schema at startup.

```mermaid
flowchart LR
    C[HTTP client] --> S[Spring Security]
    S --> A[REST controllers]
    A --> B[Domain services]
    B --> R[Spring Data JPA repositories]
    R --> P[(PostgreSQL)]
    F[Flyway] --> P
```

See [architecture and engineering decisions](docs/architecture.md) for the domain model and transaction flows.

## API overview

All paths are relative to `http://localhost:8080`. Except signup and login, endpoints require a bearer JWT.

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/signup` | Register a user |
| POST | `/api/login` | Obtain a JWT |
| GET | `/api/profile` | Read the current user's profile |
| PUT | `/api/profile` | Update the current user's profile |
| DELETE | `/api/profile` | Delete the current user's account, subject to constraints |
| GET | `/api/wallet` | Retrieve the current user's wallet |
| POST | `/api/wallet/fund` | Fund the current user's wallet |
| PUT | `/api/transaction` | Transfer funds to another user |
| GET | `/api/transaction` | List transactions involving the current user |
| GET | `/api/transaction/{id}` | Retrieve a transaction involving the current user |

See the [OpenAPI specification](docs/openapi.yaml), [Swagger preview instructions](docs/swagger.md), and [API implementation notes](docs/api-implementation.md). The [design diagrams](docs/design/README.md) include the ERD, UML classes, and signup/transfer sequences.

## Run locally

Prerequisites: JDK 25, Docker with Compose, OpenSSL, and a shell (Linux, macOS or WSL). Maven is provided by the wrapper.

From the repository root, start PostgreSQL:

```sh
docker compose up -d postgres
```

Generate local development RSA keys if you have not already created them. Do not overwrite keys used by an existing environment.

```sh
mkdir -p "$HOME/.ledgerflow/keys"
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 \
  -out "$HOME/.ledgerflow/keys/private.pem"
openssl pkey -in "$HOME/.ledgerflow/keys/private.pem" -pubout \
  -out "$HOME/.ledgerflow/keys/public.pem"
chmod 600 "$HOME/.ledgerflow/keys/private.pem"
```

Configure the datasource if different from the local Compose defaults:

| Environment variable | Local default |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/ledgerflow` |
| `DB_USER` | `ledgerflow` |
| `DB_PASSWORD` | `ledgerflow` (development only) |

Start the application:

```sh
cd backend
./mvnw spring-boot:run
```

Flyway applies migrations and Hibernate validates the schema. V1 and V2 were revised during development; use a fresh local database, or reconcile previously applied migration checksums through a reviewed migration plan. Do not delete data or bypass checksum validation in a persistent environment.

## Testing

From `backend/`:

```sh
./mvnw clean test
```

The context-load and financial integration tests use the PostgreSQL 16 Testcontainer through `@ServiceConnection`. Docker and the development RSA keys above are required; no separate Compose database is needed for these tests.

The included Surefire reports record 15 service unit tests, 1 context-load test, 5 concurrency tests, 4 idempotency tests and 1 atomicity test: **26 passed, 0 failures, 0 errors, 0 skipped**. These reports were inspected, not independently rerun.

See [testing evidence and deferred coverage](docs/testing.md).

## Repository layout

```text
ledgerflow/
├── README.md
├── compose.yaml
├── docs/                 # Design artifacts, API specification and technical notes
└── backend/
    ├── pom.xml
    ├── mvnw
    └── src/
        ├── main/
        │   ├── java/com/ledgerflow/backend/
        │   └── resources/db/migration/
        └── test/java/
```

## Limitations and next work

- Dedicated controller, security, repository, validation, end-to-end and load test suites are deferred.
- JWT identity uses a mutable email address. Mitigate before public deployment (for example, disable email changes or migrate to immutable user IDs).
- Local database credentials, RSA key handling, CORS and SQL logging require deployment review. The backend remains a simulated wallet system; there is no external payment processing or double-entry accounting ledger.
- Deployment is pending. No external payment integration, production financial certification or live payment processing is claimed.

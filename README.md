# LedgerFlow

LedgerFlow is a Java/Spring Boot backend for managing simulated digital wallets and transferring funds between registered users. It is a personal software engineering project focused on financial consistency, relational data modeling, authentication, and reliable transaction processing.

> **Development status:** Core backend features are implemented. Automated verification of concurrency, idempotency, rollback, and critical regressions is still in progress. This is an educational backend, not a production payment system. Use synthetic data only; do not expose this development version publicly.

## Features

- Account registration, login and profile management
- Wallet creation and balance retrieval
- Wallet funding and internal funding records
- Transfers between registered users, addressed by username
- Transaction history and individual transaction retrieval
- RSA-signed JWT authentication and BCrypt password hashing
- Input validation, transactional service methods, pessimistic wallet locking and idempotency keys
- PostgreSQL schema migrations managed by Flyway

The reliability mechanisms are implemented, but their end-to-end guarantees have not yet been fully verified. Funding history is persisted internally; there is no separate funding-history HTTP endpoint in the inspected version.

## Technology stack

| Area | Technology |
|---|---|
| Language | Java 25 |
| Application | Spring Boot 4.2.0, Spring MVC |
| Persistence | Spring Data JPA, Hibernate, PostgreSQL 16 |
| Migrations | Flyway |
| Security | Spring Security, OAuth2 Resource Server, RSA JWT, BCrypt |
| Testing | JUnit Jupiter, Mockito, Spring Boot Test; Testcontainers setup in progress |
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

Flyway applies migrations and Hibernate validates the schema. The current snapshot has known functional defects; startup alone does not establish that financial workflows are correct. See the testing notes for verification status.

## Testing

From `backend/`:

```sh
./mvnw test
```

The original Spring context-load test requires an available configured PostgreSQL instance and RSA keys. Isolated PostgreSQL integration tests are being prepared using Testcontainers and require Docker.

The previously inspected build reports contain 15 service unit tests and one Spring context-load test, all reported passing. These results are historical, not a claim that the current checkout passes or that financial guarantees have been verified.

See [testing status and remaining verification](docs/testing.md).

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

- Concurrency, duplicate-request behavior and rollback still require real-database verification.
- Known defects from the test review must be corrected and covered by targeted regression tests.
- The initial API specification and design diagrams must be synchronized with the final backend contracts.
- Deployment is pending. No external payment integration, production financial certification or live payment processing is claimed.

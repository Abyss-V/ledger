# Architecture and engineering decisions

This describes the inspected backend implementation, not a redesign or a certification of correctness. Retain the initial ERD, class diagram, sequence diagrams and ADRs alongside this document.

## Application structure

| Package | Responsibility |
|---|---|
| `authentication` | Signup, login, password encoding, JWT issuance |
| `security` | Security filter chain, user details lookup, RSA JWT encoder/decoder |
| `user` | Profile retrieval, update and deletion |
| `wallet` | Wallet retrieval, funding, wallet locking, persisted funding records |
| `transaction` | Transfers and transaction retrieval |
| `exception` | Domain exceptions and HTTP ProblemDetail mapping |

Controllers use request and response objects; services coordinate business operations; Spring Data repositories provide persistence. The service layer is the intended location of transaction boundaries. Not all response DTOs are fully isolated from persistence entities in the inspected version.

## Domain model

```mermaid
erDiagram
    WALLETS ||--o{ USERS : referenced_by
    USERS ||--o{ TRANSACTIONS : sends
    USERS ||--o{ TRANSACTIONS : receives
    USERS ||--o{ FUNDING : makes
    WALLETS {
        uuid id PK
        uuid wallet_card_number UK
        decimal amount
        timestamptz created_at
    }
    USERS {
        uuid id PK
        string username UK
        string email UK
        string number UK
        string adresse
        string role
        string password
        uuid wallet_id FK
        timestamptz created_at
    }
    TRANSACTIONS {
        uuid id PK
        uuid sender FK
        uuid receiver FK
        uuid idempotency_key
        decimal amount
        string description
        timestamptz created_at
    }
    FUNDING {
        uuid id PK
        uuid user_id FK
        uuid idempotency_key
        decimal amount
        timestamptz created_at
    }
```

The application models a one-to-one user/wallet relationship. In the inspected V1 migration, `users.wallet_id` is non-null and references `wallets.id`, but lacks a unique constraint; the diagram depicts the database constraint rather than claiming the intended cardinality is enforced. V2 enforces unique `(sender, idempotency_key)` and `(user_id, idempotency_key)` pairs. Foreign keys restrict deletion of referenced rows.

## Transfer flow

```mermaid
sequenceDiagram
    participant C as Client
    participant S as TransactionService
    participant R as Repositories
    participant D as PostgreSQL
    C->>S: Transfer request + idempotency key
    S->>R: Lookup duplicate key and participants
    S->>R: Lock sender wallet
    R->>D: Pessimistic write lock
    S->>R: Lock receiver wallet
    R->>D: Pessimistic write lock
    S->>S: Check sufficient balance
    S->>R: Update both wallet balances
    S->>R: Save transaction record
    Note over S,D: Intended single service transaction; commit/rollback on exit
    S-->>C: Transaction response via controller
```

The sequence describes the current call order, not necessarily the exact order Hibernate emits SQL. Hibernate can defer SQL until flush or commit. Self-transfer and duplicate checks also occur in the service. Funding acquires a wallet write lock, checks the amount and duplicate key, updates the wallet and creates a funding record.

## Engineering decisions

| Decision | Rationale | Trade-off / verification |
|---|---|---|
| Modular monolith | Simple deployment and local database transactions | Modules share one application and database |
| `BigDecimal` and PostgreSQL decimal | Avoid binary floating-point error in monetary calculations | Scale, precision and bounds must remain aligned |
| Service transactions (`@Transactional`) | Group related financial writes under one transaction | Rollback and transaction boundaries require integration tests |
| Pessimistic write locking | Serialize competing writes to a wallet | Blocking, stale managed entities and deadlocks need verification |
| Idempotency keys and unique constraints | Detect repeated operations and avoid duplicate financial effects | Lookup scope and constraint scope must agree; duplicate rejection is not response replay |
| Flyway and Hibernate validation | Explicit, versioned schema changes | Migrations must reflect business rules and entity mappings |
| RSA JWT and BCrypt | Stateless bearer authentication and password hashing | Identity lifecycle, private key handling and response data minimization matter |

## Known implementation gaps

The reviewed snapshot is not a finished production system. The test review identified funding balance replacement instead of addition, an incompatible zero-balance constraint, amount null-check ordering, self-transfer UUID comparison, potential opposing-transfer deadlocks, idempotency lookup scope mismatches, non-atomic account deletion and response data exposure. Mutable email-based JWT identity also needs review. These findings should be tracked until fixed and verified, not described as resolved based on intended changes.


## Rendered design diagrams

See [design documentation](design/README.md) for source-derived ERD, domain and service class diagrams, and signup and transfer sequence diagrams.

# Architecture and engineering decisions

This describes the inspected backend implementation, not a redesign or a certification of correctness. Aligned with the December 11, 2026 `ledger(3).zip` source and the accompanying diagrams.

## Application structure

| Package | Responsibility |
|---|---|
| `authentication` | Signup, login, password encoding, JWT issuance |
| `security` | Security filter chain, user details lookup, RSA JWT encoder/decoder |
| `user` | Profile retrieval, update and deletion |
| `wallet` | Wallet retrieval, funding, wallet locking, persisted funding records |
| `transaction` | Transfers and transaction retrieval |
| `exception` | Domain exceptions and HTTP ProblemDetail mapping |

Controllers use request and response objects; services coordinate business operations; Spring Data repositories provide persistence. The service layer owns financial transaction boundaries. Transaction responses expose participant usernames rather than User entities. The profile DTO still contains a nested Wallet entity.

## Domain model

```mermaid
erDiagram
    WALLETS ||--o| USERS : referenced_by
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
        uuid wallet_id FK,UK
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

V1 enforces non-negative wallet balances and a non-null, unique `users.wallet_id` foreign key. Each user has one wallet; each wallet can be referenced by at most one user. V2 requires positive transaction and funding amounts, distinct sender and receiver, and unique `(sender, idempotency_key)` and `(user_id, idempotency_key)` pairs. Foreign keys restrict deletion of referenced rows. `User.wallet` is mapped with lazy fetching.

## Transfer flow

```mermaid
sequenceDiagram
    participant C as Client
    participant S as TransactionService
    participant R as Repositories
    participant D as PostgreSQL
    C->>S: Transfer request + idempotency key
    S->>R: Lookup sender and receiver
    S->>S: Reject self-transfer; order by user UUID
    S->>R: Lock both wallets in user-ID order
    R->>D: Pessimistic write locks
    S->>R: Check sender-scoped idempotency key
    R-->>S: Existing or empty
    S->>S: Check sufficient balance
    S->>R: Update both wallet balances
    S->>R: Save transaction record
    Note over S,D: Single service transaction; commit/rollback on exit
    S-->>C: Transaction response via controller
```

The sequence describes the current call order, not necessarily the exact order Hibernate emits SQL. Hibernate can defer SQL until flush or commit. The locks are acquired in ascending **user UUID** order (not wallet UUID order). The sender-scoped duplicate check happens after both locks are held and before balance modifications. Under PostgreSQL READ COMMITTED, the waiting request can observe the committed duplicate. Funding locks the user wallet, looks up the user-scoped key, validates the amount, rejects duplicates, adds the amount to the wallet, and stores the requested amount in funding history, all in one transaction.

## Engineering decisions

| Decision | Rationale | Trade-off / verification |
|---|---|---|
| Modular monolith | Simple deployment and local database transactions | Modules share one application and database |
| `BigDecimal` and PostgreSQL decimal | Avoid binary floating-point error in monetary calculations | Scale, precision and bounds must remain aligned |
| Service transactions (`@Transactional`) | Group related financial writes under one transaction | Transfer rollback exercised by a real-database fault-injection test |
| Pessimistic write locking | Serialize competing writes to a wallet | Lazy wallet fetching and consistent lock order address observed races; contention and other deadlocks remain possible |
| Idempotency keys and unique constraints | Detect repeated operations and avoid duplicate financial effects | Scoped lookups match SQL uniqueness; duplicate rejection (409) is not response replay |
| Flyway and Hibernate validation | Explicit, versioned schema changes | Migrations must reflect business rules and entity mappings |
| RSA JWT and BCrypt | Stateless bearer authentication and password hashing | Identity lifecycle, private key handling and response data minimization matter |

## Verification and known limitations

The current source includes fixes for stale wallet loading, lock ordering, funding balance and history amount, null validation, UUID value comparison, scoped idempotency, transactional account deletion, signup exception propagation and participant response exposure. The included reports show 26 passing tests; see [testing](testing.md) for exact coverage and limitations.

Mutable email-based JWT identity was explicitly deferred. An old token can remain valid after an email change and could resolve to another account if the original email is reused. Mitigate before public exposure. Account deletion is transactional, but constraint failures deferred until commit may bypass the service catch block; HTTP behavior has not been tested. The revised V1/V2 migrations target a fresh schema; previously applied versions need a migration reconciliation plan. This is a simulated wallet backend, not a production payment or double-entry ledger system.


## Rendered design diagrams

See [design documentation](design/README.md) for source-derived ERD, domain and service class diagrams, and signup and transfer sequence diagrams.

# Testing and verification status

## Current evidence

The inspected archive includes Maven Surefire reports for the following tests:

| Test class | Tests | Reported failures / errors |
|---|---:|---:|
| `WalletServiceTest` | 7 | 0 / 0 |
| `TransactionServiceTest` | 4 | 0 / 0 |
| `UserServiceTest` | 4 | 0 / 0 |
| `BackendApplicationTests` | 1 | 0 / 0 |
| Total | 16 | 0 / 0 |

The first three classes use Mockito; the last is a Spring context-load test. The reports are historical and were not rerun for this documentation update. The service tests have known assertion gaps and do not establish real database correctness. Manual curl testing was also performed during development, but its exact coverage is not recorded.

## Remaining agreed scope

Testing is paused while the documentation is prepared. The following four areas remain in scope when testing resumes.

| Area | Cases | Approximate count |
|---|---|---:|
| Concurrency | Double spending, concurrent funding, lost updates, opposing transfers | 4–6 |
| Idempotency | Sequential and concurrent duplicate funding and transfers | 4 |
| Atomicity | Rollback after a financial operation fails | 2–3 |
| Regression | Important previously discovered defects | 2–4 |

The counts are planning estimates, not coverage targets. A test can cover more than one guarantee. Dedicated controller, security, repository, validation, end-to-end and performance suites are deferred unless explicitly brought back into scope.

Use a real isolated PostgreSQL 16 instance for financial integration tests. Testcontainers dependencies have been installed according to the developer's report, but the updated test configuration and results are not present in the reviewed archive. The existing Spring context-load test is not evidence of concurrency, idempotency or rollback correctness.

The important assertions are committed balances, persisted transaction/funding counts, and expected operation outcomes. A successful HTTP response or an exception alone is insufficient.

## Execution

Run from `backend/` using JDK 25:

```sh
./mvnw test
```

The original context-load test requires database and RSA-key configuration (see the root README). Testcontainers-based tests will require Docker. Use a separate test database and do not point destructive tests at real or shared development data.

Update this document with actual execution results after the deferred tests and bug fixes are complete.

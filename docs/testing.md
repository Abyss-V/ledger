# Testing and verification status

## Current evidence

The December 11, 2026 `ledger(3).zip` archive contains the following Maven Surefire reports. These were inspected, not independently rerun.

| Test class | Tests | Failures / errors / skipped |
|---|---:|---:|
| `WalletServiceTest` | 7 | 0 / 0 / 0 |
| `TransactionServiceTest` | 4 | 0 / 0 / 0 |
| `UserServiceTest` | 4 | 0 / 0 / 0 |
| `BackendApplicationTests` | 1 | 0 / 0 / 0 |
| `TransactionConcurrencyTest` | 5 | 0 / 0 / 0 |
| `TransactionIdempotencyTest` | 4 | 0 / 0 / 0 |
| `TransactionAtomicityTest` | 1 | 0 / 0 / 0 |
| **Total** | **26** | **0 / 0 / 0** |

The three service unit-test classes use Mockito. The context and financial integration tests use Spring Boot Test with `TestContainersConfig`, PostgreSQL 16 and `@ServiceConnection`. Integration tests invoke real services, seed synthetic users and wallets, and authenticate using the SecurityContext; they do not exercise the HTTP/JWT filter chain.

## Completed scope

| Area | Actual cases | Evidence / assertions |
|---|---|---|
| Concurrency (5) | Double spending; concurrent debits; concurrent credits; opposing transfers; funding + transfer | Operation outcomes, committed wallet balances and transaction counts |
| Idempotency (4) | Sequential and concurrent duplicate transfers and funding | DuplicateException and record counts; concurrent cases also assert balances |
| Atomicity (1) | Transfer persistence failure | Temporary PostgreSQL CHECK constraint rejects a unique test key; original balances and zero transaction records verified; constraint removed in finally |
| Regression | Covered by existing tests | Previously observed stale balance, lost updates, deadlock and duplicate-request scenarios |

Concurrent tests use two executor threads and CountDownLatch coordination, with timeouts and per-thread authentication. They do not enumerate every possible scheduling interleaving. The opposing-transfer case is one `@Test`, not a repeated stress test. The sequential duplicate tests currently check record counts, not balances; the funding/transfer concurrency test checks balances and transfer records, not funding record contents. These are limitations of the evidence, not claims of missing implementation. The fixed funding null unit test passes a null amount.

## Deferred scope

| Category | What it would verify |
|---|---|
| Controller / HTTP contract | Routing, status codes, required headers, response JSON and ProblemDetail |
| Security | Missing, invalid or expired JWTs, participant authorization, identity lifecycle and sensitive data exposure |
| Repository | Custom queries, relationships, constraint behavior in isolation |
| Validation | DTO boundaries, null/blank values, amount precision and malformed inputs |
| End-to-end | Signup → login → fund → transfer → history over actual HTTP |
| Performance / load | Latency, throughput, contention and connection-pool behavior |
| Additional atomicity / regression | Funding, signup and deletion rollback; additional targeted assertions if future changes warrant them |

Dedicated suites were deferred to keep the educational project focused. Existing tests also serve as regression tests; this is not exhaustive coverage. A brief local authenticated HTTP smoke test remains appropriate before deployment.

## Execution

From `backend/`, using JDK 25 and a working Docker environment:

```sh
./mvnw clean test
```

Generate RSA development keys using the [root README](../README.md). `@ServiceConnection` supplies the Testcontainer datasource; a separate local Compose database is not needed for the integration tests. Do not run fault-injection tests against a persistent or shared database. The report count above is evidence from the submitted archive, not a fresh execution or coverage percentage.

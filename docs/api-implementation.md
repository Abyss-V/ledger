# Current API implementation notes

This is a source-derived companion to the reconstructed [OpenAPI specification](openapi.yaml). Updated against `ledger(3).zip` (December 11, 2026). Routes and request shapes are taken from the inspected controllers and DTOs; runtime behavior was not retested.

## Authentication

`POST /api/signup` accepts JSON fields `username`, `email`, `adresse`, `number` and `password`. Username length is 3–50, address length 10–100, phone number length exactly 10 (no digit-only rule in this DTO), password at least 8, and email must be nonblank and valid. The response DTO contains `username`, `email` and `role`.

`POST /api/login` accepts `email` and `password`; the controller returns the encoded JWT string, not a JSON token object. The token has a 900-second lifetime and uses email as the subject. Email changes remain supported; the mutable-identity risk is deferred and must be mitigated before public deployment.

All other endpoints require `Authorization: Bearer <token>`.

## Profile and wallet

- `GET /api/profile`: username, email, role, adresse, number, walletId (a nested wallet object in the inspected DTO), createdAt.
- `PUT /api/profile`: optional username, email, adresse, number and password, subject to DTO validation. Returns the profile DTO.
- `DELETE /api/profile`: HTTP 200 with no body on successful deletion; referenced accounts can be rejected by foreign key constraints.
- `GET /api/wallet`: walletCardNumber, amount and createdAt.
- `POST /api/wallet/fund`: requires a UUID in the `Idempotency-Key` header (case-insensitive) and a JSON number as the body, not an object. On success, HTTP 200 with no body.

Funding request example (development only):

```sh
curl -X POST http://localhost:8080/api/wallet/fund \
  -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' \
  -H "Idempotency-Key: $(uuidgen)" \
  -d '50.00'
```

The funding service checks for a positive amount, at most two decimal places and a maximum of 999999999999.99. The service rejects null before using the amount, locks the wallet, checks the user-scoped key, adds the requested amount to the current balance and records that amount in funding history. Funding records are stored internally; no public funding-history route is present.

## Transfers

`PUT /api/transaction` requires a UUID in the `Idempotency-Key` header and a JSON object with `receiver` (username), `amount` and `description`. Amount is positive with at most 12 integer digits and 2 fractional digits; description is nonblank and at most 255 characters.

```sh
curl -X PUT http://localhost:8080/api/transaction \
  -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' \
  -H "Idempotency-Key: $(uuidgen)" \
  -d '{"receiver":"bob","amount":20.00,"description":"Example transfer"}'
```

For a retry of the same intended operation, reuse the original idempotency key instead of generating another one. Duplicate detection rejects an existing key with HTTP 409; it does not replay the original response. Keys are scoped per sender for transfers and per user for funding, separately. The lookup happens after wallet locking and is backed by a matching database unique constraint.

`GET /api/transaction` lists transactions involving the current user. `GET /api/transaction/{id}` retrieves an individual transaction if the authenticated user is a participant. The list is merged in service code; no explicit sorting or pagination is implemented.

The current transaction response contains `id`, `sender`, `receiver`, `amount`, `description` and `createdAt`. Both participant fields are username strings, not serialized User entities. No password hash, email, address or phone is included in this DTO.

## Error contract

The current `GlobalExceptionHandler` maps custom domain exceptions to Spring `ProblemDetail`. Not-found maps to 404; duplicate, signup, conflict, deletion rejection, funding and transaction exceptions map to 409; constraint-violation exceptions map to 400; custom unauthorized and login exceptions map to 401 and 403 respectively. Standard Spring request parsing, validation and security failures can follow separate framework handling. Database errors outside the custom exception mappings, including commit-time failures, are not guaranteed to have the same response shape. Duplicate email is handled by SignupException (409); other uniqueness violations are not necessarily mapped to 409.

## OpenAPI synchronization

The replacement specification covers all ten controller operations. The YAML and JSON are synchronized with the current source. Verify actual HTTP responses in a local smoke test before deployment. The inspected Maven configuration does not include a Springdoc/OpenAPI UI dependency; no live Swagger UI is claimed here.

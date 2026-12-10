# Current API implementation notes

This is a source-derived contract reference for reconciling the initial `openapi.yaml`. The original specification was not available in the backend archive, so this document does not replace it or claim it has been updated or validated. Routes and request shapes are taken from the inspected controllers and DTOs; runtime behavior was not retested.

## Authentication

`POST /api/signup` accepts JSON fields `username`, `email`, `adresse`, `number` and `password`. Username length is 3–50, address length 10–100, phone number length exactly 10 (no digit-only rule in this DTO), password at least 8, and email must be nonblank and valid. The response DTO contains `username`, `email` and `role`.

`POST /api/login` accepts `email` and `password`; the controller returns the encoded JWT string, not a JSON token object. The token has a 900-second lifetime and uses email as the subject in the reviewed implementation.

All other endpoints require `Authorization: Bearer <token>`.

## Profile and wallet

- `GET /api/profile`: username, email, role, adresse, number, walletId (a nested wallet object in the inspected DTO), createdAt.
- `PUT /api/profile`: optional username, email, adresse, number and password, subject to DTO validation. Returns the profile DTO.
- `DELETE /api/profile`: HTTP 200 with no body on successful deletion; referenced accounts can be rejected by foreign key constraints.
- `GET /api/wallet`: walletCardNumber, amount and createdAt.
- `POST /api/wallet/fund`: requires a UUID in the `idempotency_key` header and a JSON number as the body, not an object. On success, HTTP 200 with no body.

Funding request example (development only):

```sh
curl -X POST http://localhost:8080/api/wallet/fund \
  -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' \
  -H "idempotency_key: $(uuidgen)" \
  -d '50.00'
```

The funding service checks for a positive amount, at most two decimal places and a maximum of 999999999999.99. The current snapshot has known funding and null-check defects. Funding records are stored internally; no public funding-history route is present.

## Transfers

`PUT /api/transaction` requires a UUID in the `Idempotency-Key` header and a JSON object with `receiver` (username), `amount` and `description`. Amount is positive with at most 12 integer digits and 2 fractional digits; description is nonblank and at most 255 characters.

```sh
curl -X PUT http://localhost:8080/api/transaction \
  -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' \
  -H "Idempotency-Key: $(uuidgen)" \
  -d '{"receiver":"bob","amount":20.00,"description":"Example transfer"}'
```

For a retry of the same intended operation, reuse the original idempotency key instead of generating another one. Current duplicate detection rejects an existing key; it does not replay the original response.

`GET /api/transaction` lists transactions involving the current user. `GET /api/transaction/{id}` retrieves an individual transaction if the authenticated user is a participant. The list is merged in service code; no explicit sorting or pagination is implemented.

The current transaction response contains `id`, `sender`, `receiver`, `amount`, `description` and `createdAt`. The participant fields expose persistence entities in the reviewed snapshot and must be replaced with safe response DTOs before deployment. Do not use real user data while that issue remains unresolved. Update the OpenAPI response schema after the fix rather than publishing a purported final safe schema now.

## Error contract

The current `GlobalExceptionHandler` maps custom domain exceptions to Spring `ProblemDetail`. Not-found and duplicate exceptions map to 404 in the inspected code, funding and transaction exceptions to 409, and constraint-violation exceptions to 400. Standard Spring request parsing, validation and security failures can follow separate framework handling. The existing duplicate response status and different funding/transfer header names should be reconciled in the final API specification; this document preserves the inspected contract rather than silently changing it.

## OpenAPI synchronization

Compare the existing design specification against all ten controller operations, the actual methods, header names, body shapes, authentication requirements and current response DTOs. Regenerate or validate the final specification after the pending response and behavior fixes. The inspected Maven configuration does not include a Springdoc/OpenAPI UI dependency; no live Swagger UI is claimed here.

# Swagger / OpenAPI

The [OpenAPI YAML](openapi.yaml) and [JSON](openapi.json) describe the same ten controller operations in the inspected source. They reflect the December 11, 2026 source: shared Idempotency-Key header, 409 duplicate responses and username-only transfer participants.

## Open locally

From the repository root, run:

```bash
docker run --rm -p 127.0.0.1:8081:8080 \
  -e SWAGGER_JSON=/spec/openapi.json \
  -e SUPPORTED_SUBMIT_METHODS='[]' \
  -v "$PWD/docs:/spec:ro" \
  docker.swagger.io/swaggerapi/swagger-ui
```

Open http://localhost:8081. This previews the static specification without adding a Spring dependency or changing the existing backend. Interactive submissions are disabled for this preview; the deferred mutable-email JWT risk and deployment configuration still require mitigation. You can alternatively import `docs/openapi.yaml` into Swagger Editor. The official Docker configuration is documented at https://swagger.io/docs/open-source-tools/swagger-ui/usage/installation/.

## Before enabling interactive requests or publishing

- Mitigate mutable-email JWT identity and review development credentials, key management, CORS and network exposure.
- Validate the final OpenAPI file with Swagger Editor and compare against live HTTP responses. Standard framework-generated errors and exact login error/content negotiation were not runtime verified.
- If you later want an embedded `/swagger-ui/index.html` endpoint, add a Springdoc version compatible with your actual Spring Boot version and explicitly configure access. No embedded Swagger integration is included in this docs-only update.

Use synthetic data only. Do not expose this development version publicly until the security and deployment issues are addressed.

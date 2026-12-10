# Swagger / OpenAPI

The [OpenAPI YAML](openapi.yaml) and [JSON](openapi.json) describe the same ten controller operations in the inspected source. They intentionally retain the existing HTTP methods, header spelling, response fields, and duplicate-error mapping rather than proposing new endpoints.

## Open locally

From the repository root, run:

```bash
docker run --rm -p 127.0.0.1:8081:8080 \
  -e SWAGGER_JSON=/spec/openapi.json \
  -e SUPPORTED_SUBMIT_METHODS='[]' \
  -v "$PWD/docs:/spec:ro" \
  docker.swagger.io/swaggerapi/swagger-ui
```

Open http://localhost:8081. This previews the static specification without adding a Spring dependency or changing the existing backend. Interactive submissions are disabled for this development snapshot; the backend currently has known sensitive-response and signup defects. You can alternatively import `docs/openapi.yaml` into Swagger Editor. The official Docker configuration is documented at https://swagger.io/docs/open-source-tools/swagger-ui/usage/installation/.

## Before enabling interactive requests or publishing

- Update participant response schemas after replacing direct `User` entity exposure.
- Correct known backend defects; synchronize headers and error codes only if you change them in code.
- Validate the final OpenAPI file with Swagger Editor and compare against live HTTP responses. Standard framework-generated errors and exact login error/content negotiation were not runtime verified.
- If you later want an embedded `/swagger-ui/index.html` endpoint, add a Springdoc version compatible with your actual Spring Boot version and explicitly configure access. No embedded Swagger integration is included in this docs-only update.

Do not publish the backend or use real personal information until known defects and deferred verification are resolved.

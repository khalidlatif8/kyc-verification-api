# KYC Verification API

A fintech **Know Your Customer (KYC) verification API** built with Java 21 and Spring Boot 3 — a portfolio project by [Khalid Abdul Latif](https://github.com/khalidlatif8), a backend engineer in Berlin with experience building KYC/KYB verification flows and financial e-banking services.

> This is a portfolio demo inspired by real KYC workflows. The identity provider is simulated via a webhook endpoint; it is not connected to Sumsub or any live provider, and it stores document *metadata* only, never document files or personal data beyond the demo fields shown below.

## What it does

- Create a verification case for a customer (`PENDING`)
- Record uploaded identity-document metadata (type, file name, SHA-256 checksum) → `DOCUMENTS_UPLOADED`
- Submit the case for provider review → `IN_REVIEW`
- Receive a provider webhook callback → `APPROVED` or `REJECTED` (rejected cases can re-upload documents)
- Full audit trail for every step, queryable per case
- Illegal status transitions are rejected with `409 Conflict`; duplicate webhooks are handled idempotently

```mermaid
stateDiagram-v2
    [*] --> PENDING: create case
    PENDING --> DOCUMENTS_UPLOADED: add document
    DOCUMENTS_UPLOADED --> IN_REVIEW: submit
    IN_REVIEW --> APPROVED: provider webhook
    IN_REVIEW --> REJECTED: provider webhook
    REJECTED --> DOCUMENTS_UPLOADED: re-upload documents
    APPROVED --> [*]
```

## Tech stack

| Area | Choice |
|---|---|
| Language / framework | Java 21, Spring Boot 3.3 |
| API | REST, Bean Validation, OpenAPI / Swagger UI |
| Persistence | PostgreSQL, Spring Data JPA, Flyway migrations |
| Security | API-key auth (`X-API-Key`), separate webhook secret, constant-time key comparison |
| Cache / infra | Redis included in Compose for rate-limiting/session work (roadmap) |
| Testing | JUnit 5, MockMvc integration tests on H2, GitHub Actions CI |
| Packaging | Multi-stage Dockerfile, Docker Compose (API + PostgreSQL + Redis) |

## Run it (one command)

```bash
docker compose up --build
```

Then open Swagger UI: <http://localhost:8080/swagger-ui.html>
(click **Authorize** and enter the demo API key `demo-api-key-change-me`).

### Run locally without Docker

Requires Java 21, Maven, and a PostgreSQL database named `kyc` (user/password `kyc`/`kyc`), or override `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`.

```bash
mvn spring-boot:run
```

## API examples

```bash
API=http://localhost:8080
KEY=demo-api-key-change-me

# 1. Create a case
curl -s -X POST $API/api/cases -H "X-API-Key: $KEY" -H 'Content-Type: application/json' -d '{
  "externalReference": "user-1001",
  "fullName": "Ada Example",
  "email": "ada@example.com",
  "countryCode": "DE"
}'

# 2. Record an uploaded document (metadata + checksum; bytes go to object storage in production)
curl -s -X POST $API/api/cases/{id}/documents -H "X-API-Key: $KEY" -H 'Content-Type: application/json' -d '{
  "documentType": "PASSPORT",
  "fileName": "passport.pdf",
  "contentType": "application/pdf",
  "sizeBytes": 12345,
  "checksumSha256": "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"
}'

# 3. Submit for review
curl -s -X POST $API/api/cases/{id}/submit -H "X-API-Key: $KEY"

# 4. Simulate the identity-provider webhook
curl -s -X POST $API/api/webhooks/provider \
  -H "X-Webhook-Secret: demo-webhook-secret-change-me" -H 'Content-Type: application/json' -d '{
  "externalReference": "user-1001",
  "providerReference": "prov-1",
  "status": "APPROVED"
}'

# 5. Inspect the case and its audit trail
curl -s $API/api/cases/{id} -H "X-API-Key: $KEY"
curl -s $API/api/cases/{id}/audit-log -H "X-API-Key: $KEY"
curl -s "$API/api/cases?status=APPROVED" -H "X-API-Key: $KEY"
```

| Endpoint | Description |
|---|---|
| `POST /api/cases` | Create a verification case |
| `GET /api/cases?status=` | List cases (paginated, optional status filter) |
| `GET /api/cases/{id}` | Case detail with documents |
| `POST /api/cases/{id}/documents` | Record document metadata |
| `POST /api/cases/{id}/submit` | Submit for provider review |
| `POST /api/webhooks/provider` | Provider callback (webhook secret required) |
| `GET /api/cases/{id}/audit-log` | Audit trail for a case |
| `GET /actuator/health` | Health check |

## Design decisions

- **Explicit state machine** (`CaseStatus.canTransitionTo`) instead of free-form status updates, so illegal flows fail fast with a clear `409`.
- **Idempotent webhooks**: providers retry callbacks; a repeated terminal callback is logged and ignored rather than erroring.
- **Metadata-only documents**: storing checksums instead of files keeps PII out of the database; production would use pre-signed object-storage uploads.
- **Audit log as a first-class table**: compliance teams need to answer "who changed this case, when, and why" — every transition writes an audit row in the same transaction.
- **Separate webhook secret** from the client API key, compared in constant time.
- **Flyway migrations** with `ddl-auto: validate`, so schema changes are versioned and reviewed like code.

## Tests

```bash
mvn verify
```

Integration tests cover the full happy path (create → document → submit → webhook approve → audit log), illegal transitions, missing/wrong API keys, validation errors, and duplicate external references. CI runs the same command on every push and pull request.

## Roadmap

- OAuth2/JWT client authentication and signed (HMAC) webhooks
- Real provider adapter (e.g. Sumsub) behind the webhook interface
- Pre-signed S3 document uploads with virus scanning
- Redis-backed rate limiting and webhook replay protection
- Testcontainers-based PostgreSQL integration tests
- KYB (business verification) cases and risk scoring

## Author

Khalid Abdul Latif — Java / Spring Boot backend engineer, Berlin.
GitHub: [@khalidlatif8](https://github.com/khalidlatif8)

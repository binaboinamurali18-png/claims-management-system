# Claims Management System

A take-home assessment implementation for an insurance claims backend.

## Stack
- Java 21, Spring Boot 3.5, Maven
- Spring Web, Spring Data JPA, Bean Validation
- H2 in-memory database (local run)
- Kafka producer integration (disabled by default)
- Springdoc OpenAPI / Swagger UI

## Run locally
Prerequisites: JDK 21 and Maven 3.9+.

```bash
java -version
mvn -version
mvn clean test
mvn spring-boot:run
```

The application starts at `http://localhost:8080`.
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- H2 console: `http://localhost:8080/h2-console`
  - JDBC URL: `jdbc:h2:mem:claimsdb`
  - User: `sa`
  - Password: (blank)

H2 is in-memory; data is reset when the application stops.

## API quick start

Create a claim:

```bash
curl -X POST http://localhost:8080/api/v1/claims -H "Content-Type: application/json" -d '{
  "claimantName":"Asha Rao",
  "claimantEmail":"asha@example.com",
  "type":"MOTOR",
  "market":"Singapore",
  "incidentDescription":"Vehicle damaged in a road accident",
  "incidentDate":"2026-12-10",
  "estimatedAmount":2500.00
}'
```

Use the returned `id` in the following requests:

```bash
# Assign
curl -X POST http://localhost:8080/api/v1/claims/{id}/assignment -H "Content-Type: application/json" -d '{"officerName":"Jordan Lee"}'

# Request more information
curl -X POST http://localhost:8080/api/v1/claims/{id}/additional-info-requests -H "Content-Type: application/json" -d '{"message":"Please provide the repair invoice."}'

# Claimant responds
curl -X POST http://localhost:8080/api/v1/claims/{id}/additional-info -H "Content-Type: application/json" -d '{"response":"Repair invoice uploaded."}'

# Record assessment
curl -X POST http://localhost:8080/api/v1/claims/{id}/assessment -H "Content-Type: application/json" -d '{"notes":"Documents reviewed; damage is covered."}'

# Approve
curl -X POST http://localhost:8080/api/v1/claims/{id}/approve -H "Content-Type: application/json" -d '{"reason":"Covered event and documents verified.","approvedAmount":2200.00}'

# Settle
curl -X POST http://localhost:8080/api/v1/claims/{id}/settle
```

Other endpoints:
- `GET /api/v1/claims`
- `GET /api/v1/claims/{id}`
- `POST /api/v1/claims/{id}/reject` with `{"reason":"..."}`
- `GET /api/v1/dashboard`

## Kafka
Kafka publishing is deliberately disabled by default so the application runs without a broker. Start a Kafka broker, then set:
- `KAFKA_ENABLED=true`
- `KAFKA_BOOTSTRAP_SERVERS=localhost:9092`

The producer publishes JSON claim lifecycle events to `claims.events`. Create the topic in your Kafka environment if automatic topic creation is disabled.

## Design notes / assessment trade-offs
- A modular monolith is used to deliver a runnable vertical slice within the assessment timebox. Package boundaries separate API, domain, persistence and service concerns.
- REST is used for request/response workflows where the caller needs an immediate result. Kafka is used for downstream lifecycle notifications.
- Claim status transitions are guarded in the service layer.
- `@Version` provides optimistic locking against concurrent updates.
- The dashboard calculates current status counts, assigned officer workload and estimated outstanding exposure from the persisted claims.
- Authentication/authorization, document storage, audit history, idempotency, pagination, outbox delivery, currency conversion and production database migrations are intentionally left as future work. Explain these choices in the walkthrough.

## Important limitations
This is an assessment starter implementation, not a production insurance platform. Exposure currently sums estimated claim amounts for claims not rejected or settled; a production system should define currency handling and reserve rules per market. The approval rule currently prevents approval above the estimate as a deliberately simple demo rule; confirm actual business rules with stakeholders.

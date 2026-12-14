# AI Working Journal

Keep this file updated during development. The assessment asks you to record what you asked AI, what you accepted, challenged or overrode, and why.

## Initial implementation
- Asked AI to scaffold a Java 21 / Spring Boot claims backend based on the assessment brief.
- Accepted: modular-monolith structure, REST API for synchronous claimant/officer actions, JPA persistence, H2 for easy local execution, lifecycle status enum, validation and a dashboard endpoint.
- Accepted: Kafka producer is optional and disabled by default so the project starts without requiring a local broker.
- Challenged / verify personally: confirm lifecycle transitions and the exposure definition with the hiring panel; the assessment does not specify detailed business rules.
- Deliberate scope choice: authentication, document upload, multi-currency exposure, audit trail, transactional outbox, pagination and deployment infrastructure are future enhancements due to the timebox.

## Before submission
Add dated entries here describing:
1. The prompt or task you gave AI.
2. Code or design suggestions you accepted.
3. Suggestions you challenged or changed.
4. How you tested the result and what you personally verified.

Do not claim tests passed unless you ran them locally.

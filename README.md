# Course Registration + FIFO Waitlist (bounded assessment)

## Stack
Java 21, Spring Boot 3, Spring MVC REST, Jakarta Bean Validation, JUnit 5, Maven. This is a minimal single-offering prototype using in-memory state because no starter project was supplied. No frontend, database, Kafka, AWS, or identity service is introduced.

## Assumptions and policy
- Offering is fixed as `JAVA-101`, capacity is 3.
- Learner ID is the identity key; a learner can have only one active state (enrolled or waitlisted).
- Prerequisite is represented by a request boolean and must be satisfied before enrollment or waitlisting.
- Ineligible learners are rejected and never enter the queue. If an eligibility flag were to become false while queued, the promotion routine defensively skips/removes that entry; the current prototype captures `true` on entry.
- FIFO means insertion order among eligible waitlisted learners.
- Drop is valid only for a currently enrolled learner. A repeated/unknown drop is a no-op with a clear result.
- In-memory state resets on application restart; no multi-instance consistency is claimed.

## Run
```bash
mvn clean test
mvn spring-boot:run
```
Base URL: `http://localhost:8080/api/offerings/JAVA-101`

## API
- `POST /enrollments` body: `{"learnerId":"L100","prerequisiteSatisfied":true}`
- `DELETE /enrollments/L100`
- `GET /` returns capacity, enrolled learners, and waitlist order.

Responses are compact `ApiResult` records with stable result codes and readable messages. Invalid JSON/request-body validation is handled by Spring; blank IDs are rejected by service logic.

## Quick curl examples
```bash
curl -X POST http://localhost:8080/api/offerings/JAVA-101/enrollments -H 'Content-Type: application/json' -d '{"learnerId":"L100","prerequisiteSatisfied":true}'
curl -X DELETE http://localhost:8080/api/offerings/JAVA-101/enrollments/L100
curl http://localhost:8080/api/offerings/JAVA-101
```

## Invariants
1. `0 <= enrolled.size <= capacity`.
2. No learner appears in both enrolled and waitlisted collections.
3. Enrolled and waitlisted learner IDs are unique.
4. A learner failing the prerequisite is not enrolled or queued.
5. Drop and promotion happen within the same synchronized service operation.
6. Promotion scans waitlist in insertion order and fills one available seat with the earliest eligible learner.

## Concurrency / persistence
All state-changing methods and snapshot access are synchronized on the service instance, making enrollment, drop, capacity check, and promotion atomic for this single-process prototype. This does not coordinate multiple application instances. A production database version should use a transaction, a row lock or optimistic versioning on the offering, and a unique constraint on `(offering_id, learner_id)`; queue order should use a monotonic sequence.

## Tests
`RegistrationServiceTest` covers available capacity, full capacity, duplicate enrollment/waitlist, FIFO promotion, prerequisite failure, invalid/repeated drops, and blank learner IDs. A focused concurrent test is omitted because the starter did not indicate concurrent deployment and the service uses a single in-process monitor; this is a known scope limitation.

## Limitations / follow-up risks
- Fixed offering and capacity; no catalog or configuration.
- Prerequisite truth comes from caller; no external academic-record validation.
- Memory-only persistence and one-instance locking.
- No authentication/authorization, audit history, waitlist cancellation, or eligibility updates.
- HTTP error mapping is intentionally simple; service results use stable codes in response bodies.

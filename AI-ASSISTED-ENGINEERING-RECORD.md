# AI-Assisted Engineering Use Record

> Assessment submission note: this record documents the planned/used assistance for this generated starter. Before submitting, the candidate should personally run tests, inspect each file, and update this record with actual tool/version/date and any edits made. Do not claim verification that has not been performed.

## Activity 1 — Requirements decomposition
**Prompt used:** “Analyze this course-registration assessment. Extract a bounded implementation scope, assumptions, business rules, API shape, invariants, and acceptance-criteria-to-test mapping. Do not add a frontend, database, or unrelated platform features.”

**AI summary:** Keep one offering; define capacity and prerequisite behavior; distinguish enrolled/waitlisted states; enforce uniqueness; use FIFO queue; make drop plus promotion atomic; test all acceptance criteria; document memory-only limitations.

**Decision:** Accepted, with edits. Scope was narrowed to one fixed offering and an in-memory fallback because no starter project was provided. Prerequisite truth is a request field rather than an external integration.

**Files informed:** `FRD.md`, `README.md`, service and tests.

**Verification:** Manually map each acceptance criterion to service behavior and the named test cases; review invariants against all state-changing paths.

## Activity 2 — Service implementation / concurrency review
**Prompt used:** “Propose a simple Java 21 Spring Boot service for one course offering with capacity, enrollment, drop, prerequisite validation, duplicate prevention, FIFO waitlist promotion, clear result codes, and atomic in-process behavior. Explain tradeoffs and edge cases.”

**AI summary:** Use ordered collections and synchronize operations that check capacity or mutate enrollment/waitlist. Reject ineligible learners before queue entry. Return explicit results for duplicate enrollment and invalid drop.

**Decision:** Accepted and edited. Used `LinkedHashSet` for enrolled learners and `LinkedHashMap` for FIFO order. All service methods that inspect or mutate state are synchronized. No database or Kafka was added because the assessment explicitly says not to introduce infrastructure unless required.

**Files informed:** `RegistrationService.java`, API records, controller.

**Verification evidence:** Review collection uniqueness, capacity guard, drop behavior, and promotion sequence. Automated tests assert state after successful and failed operations. Run `mvn clean test` locally and record actual result before submission.

## Activity 3 — Test design
**Prompt used:** “Create focused JUnit 5 scenarios for enrollment available/full, duplicate requests, FIFO promotion, prerequisite failure, invalid and repeated drops, and state invariants. Avoid tests that only assert response text.”

**AI summary:** Assert both response codes and resulting state; use three initial enrollments to fill capacity, queue two learners, then drop one and verify the first queued learner is enrolled.

**Decision:** Accepted and edited. Added blank learner ID coverage and explicit state stability after a repeated drop.

**Files informed:** `RegistrationServiceTest.java`.

**Verification evidence:** Test names correspond to assessment criteria. Candidate should execute Maven tests, inspect failures/output, and add a concurrency test if starter conventions or evaluation environment require it.

## Independent review checklist
- [ ] Run `mvn clean test` and preserve console/test report evidence.
- [ ] Run the app and exercise POST, DELETE, and GET endpoints.
- [ ] Confirm duplicate and invalid operations do not mutate state.
- [ ] Review all AI-generated code and make at least one independently reasoned change if needed; document that change here.
- [ ] Replace this template note with actual verification outcomes; do not submit unverified claims.

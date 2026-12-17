# Functional Requirements Document — Course Registration & FIFO Waitlist

## 1. Purpose
Deliver a reliable, bounded service slice for a single course offering: enrollment, drop, and FIFO promotion. The goal is correctness, transparent assumptions, focused tests, and independent verification—not a full registration platform.

## 2. Scope
**In scope:** one offering (`JAVA-101`), capacity enforcement, prerequisite gate, duplicate protection, waitlist admission, drop, FIFO promotion, status endpoint, clear operation results, automated tests.

**Out of scope:** UI, catalog, multiple terms/offering management, payments, identity integration, production database, deployment, configurable policy engine, external prerequisite lookup.

## 3. Actors
- Learner/client: submits enrollment or drop requests.
- Registration service: validates requests, tracks seats, maintains waitlist, and promotes learners.

## 4. Functional requirements
| ID | Requirement |
|---|---|
| FR-01 | Enroll a learner when a seat is available and prerequisite is satisfied. |
| FR-02 | Reject enrollment when prerequisite is not satisfied. |
| FR-03 | If capacity is full, add a prerequisite-eligible learner to the waitlist. |
| FR-04 | Prevent duplicate enrollment and duplicate waitlist entries. |
| FR-05 | Drop only an enrolled learner; a valid drop frees a seat. |
| FR-06 | After a drop, promote the earliest eligible waitlisted learner into the free seat. |
| FR-07 | Reject invalid learner IDs and unknown/repeated drops with clear results and no state mutation. |
| FR-08 | Expose offering status including capacity, enrolled learners, and ordered waitlist. |

## 5. Business rules / assumptions
- Capacity is 3 for the prototype.
- Learner ID uniquely identifies a learner for this offering.
- Prerequisite is represented by `prerequisiteSatisfied` supplied by the caller.
- Prerequisite must be true before enrollment or waitlisting.
- Ineligible learners are rejected and do not remain in the queue. Defensive promotion code removes/skips an entry marked ineligible, though current API only admits eligible learners.
- Queue order is FIFO by insertion.
- Duplicate requests return a result code and do not alter state.
- A drop of a learner not enrolled is a no-op.

## 6. API / data design
- `POST /api/offerings/JAVA-101/enrollments` with `learnerId` and `prerequisiteSatisfied`.
- `DELETE /api/offerings/JAVA-101/enrollments/{learnerId}`.
- `GET /api/offerings/JAVA-101` for current state.
- Result object includes code, message, learner ID, and status.
- In-memory `LinkedHashSet` stores enrolled IDs; `LinkedHashMap` stores waitlist order.

## 7. Invariants
- Enrollment count never exceeds capacity.
- Learner ID is unique across active enrollment/waitlist state.
- Prerequisite-failing learners never become enrolled or waitlisted.
- Drop/promotion is atomic within the service monitor.
- Promotion selects the earliest eligible queue member.

## 8. Quality / verification
JUnit 5 tests cover seat availability, full offering, duplicate requests, FIFO promotion, prerequisite rejection, invalid/repeated drops, and blank ID validation. Run with `mvn clean test`. Code review should confirm collection operations preserve the stated invariants and synchronized methods protect all state access.

## 9. Risks and tradeoffs
Prototype state is lost on restart and locking is single-instance only. A production implementation needs transactional persistence, database uniqueness, offering-level concurrency control, authoritative prerequisite checks, and API error mapping.

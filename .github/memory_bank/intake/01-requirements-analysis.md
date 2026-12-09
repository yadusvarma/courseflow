# 01 - Requirements Analysis

## Functional Requirements

| ID | Requirement | Source Requirement Reference |
|---|---|---|
| FR-1 | Allocate an available seat to an eligible applicant after applying existing-waiter priority. | Source criterion 1; owner decisions 2.1, 2.5, 2.6 |
| FR-2 | Reject an application if the learner does not satisfy all offering prerequisites. | Source criteria 1 and 4; owner decision 2.2 |
| FR-3 | Add an eligible applicant to the waitlist once when no seat can be allocated. | Source criterion 2; owner decision 2.3 |
| FR-4 | Prevent more than one active enrollment and prevent duplicate active waitlist registration; allow new applications after rejection or voluntary drop. | Source criterion 2 and problem statement; owner decisions 2.1, 2.7 |
| FR-5 | Drop an active enrollment and make its seat available for waitlist processing. | Source criterion 3 |
| FR-6 | Promote the earliest eligible waitlisted learner when a seat is available; remove stale ineligible registrations and continue scanning. | Source criteria 3 and 4; owner decision 2.4 |
| FR-7 | Apply the approved ineligible-learner cancellation policy consistently. | Source criterion 4; owner decision 2.4 |
| FR-8 | Return clear results for invalid requests, ineligible applications, duplicate active registrations, and repeated drops. | Source criterion 5; owner decisions 2.1-2.3 |
| FR-9 | Leave state unchanged after invalid or failed operations; a rejected application must not create an enrollment or waitlist entry. | Source criterion 5; owner decisions 2.1-2.2 |
| FR-10 | Provide focused tests for available/full capacity, duplicates, FIFO, prerequisites, and invalid/repeated drops. | Source criterion 6 |
| FR-11 | Record AI engineering activity and independently verify AI-assisted changes. | Source criterion 7 |
| FR-12 | Load course offering identity, capacity, and required prerequisite IDs from an external configuration file; validate them before accepting registration operations. Required prerequisite IDs are not hardcoded in Java source. | Owner decision D-7 |

## Course-Registration System Model

The system represents one offering with a capacity, required prerequisite set, active enrollment set, and ordered waitlist. Offering identity, capacity, and required prerequisite IDs are loaded from external configuration before the offering and registration service are initialized. Learners have a stable identity and a set of completed prerequisites. An application is a learner's request to join the offering; it is not itself an enrollment or a waitlist place. Application attempts may be made over time. The brief does not require persistence of rejected application history.

The registration service is the core application boundary and owns all business logic. A minimal CLI is a thin demonstration interface that accepts input, invokes the service, and displays outcomes and current enrollment/waitlist status; business rules are tested independently of CLI I/O. No catalog, REST API, HTTP server, or web framework is in scope.

## Configuration and Eligibility

- Load course-specific offering identity, capacity, and required prerequisite IDs from an external Java `.properties` file at startup; do not hardcode these values in Java source.
- Validate the configuration before creating the active offering or accepting registration operations. Missing or malformed required configuration, an invalid course identifier, or a capacity that is not a positive integer prevents startup with a clear diagnostic. Do not silently substitute defaults.
- Parse and normalize prerequisite IDs consistently. The configured set may be empty when the offering has no prerequisites.
- Eligibility is not configurable: a learner is eligible only when their completed prerequisite set contains every configured required prerequisite ID.
- Load configuration once per process. Changes take effect after restart; live reload is out of scope.
- Registration logic receives the validated offering/configuration and does not read the properties file on each operation.
- The approved minimum Java runtime and compilation release target are Java 21. IntelliJ may use JDK 23; compile with Maven `maven.compiler.release=21` (`--release 21`) to constrain language features, APIs, and bytecode.
- Use Maven Wrapper and JUnit 5/Jupiter with pinned Maven distribution, compiler/test plugins, and dependencies compatible with Java 21.
- Registration state is held in memory and is lost on process restart; external offering configuration remains on disk and is loaded again at startup.

## Enrollment Workflow

The request-validation order is:

1. Validate the request and learner identity.
2. Check whether the learner is already enrolled or waitlisted.
3. Validate prerequisite eligibility against the full required prerequisite set.
4. If validation fails, reject the application without mutating state or triggering promotion. Do not create an enrollment or waitlist entry.
5. For a valid, eligible request, process available seats and existing waiters:
   - Existing eligible waitlisted learners have priority over the new applicant.
   - While a seat is available, examine waitlisted learners in FIFO order. Cancel and remove each learner found ineligible; promote the earliest eligible learner.
   - If no eligible waiter remains, the new eligible applicant may use a vacant seat.
   - If no seat remains after waiter processing, append the new applicant to the waitlist once; otherwise allocate a seat to the applicant.

Invalid or duplicate requests do not mutate state.

## Drop Workflow

1. Validate that the learner is currently enrolled.
2. Remove the learner atomically from the enrolled set.
3. Examine the waitlist in FIFO order, cancel and remove each learner found ineligible, then promote the earliest remaining eligible learner if one exists.
4. Remove the promoted learner from the waitlist and add them to active enrollment in the same atomic state transition.
5. If no eligible waiter remains, leave the seat available for a later eligible applicant.

Repeated, unknown, or otherwise invalid drops return an explicit failure and no mutation.
A learner who voluntarily drops may submit a new application later. They receive no priority from the previous enrollment or any previous waitlist position.

## Promotion and Eligibility

- Check eligibility when an application is submitted and immediately before promotion.
- If an existing waitlist entry is found ineligible at promotion time, cancel/remove that entry and continue scanning in FIFO order. Do not preserve its queue position.
- Promote the earliest remaining eligible learner. Existing eligible waitlisted learners have priority over a new eligible applicant.
- If no eligible waiter can use the vacancy, a new eligible applicant may take it. Do not reserve capacity indefinitely for ineligible entries.
- If a canceled learner later becomes eligible, they must submit a fresh application and receive a new queue position.
- Application validation (request/identity, active enrollment or waitlist duplicate, then prerequisites) precedes promotion side effects. Invalid, ineligible, or duplicate requests do not trigger unrelated promotion.

## Business Rules and Invariants

| ID | Invariant |
|---|---|
| INV-1 | A learner has at most one active enrollment in the offering at a time; after a voluntary drop, a new eligible application may create a later active enrollment. |
| INV-2 | Enrollment count never exceeds offering capacity. |
| INV-3 | The waitlist contains no duplicate learner entries. |
| INV-4 | Only eligible learners may be enrolled or admitted to the waitlist; eligibility is checked on application and immediately before promotion. |
| INV-5 | Promotion examines the waitlist in FIFO order, cancels/removes entries found ineligible, and promotes the earliest remaining eligible learner. |
| INV-6 | Dropping removes the learner's active enrollment and does not remove other waitlist entries except those found ineligible during the required promotion scan. |
| INV-7 | A failed or invalid operation leaves all affected state unchanged. |
| INV-8 | A learner cannot be actively enrolled and waitlisted for the same offering at the same time. |
| INV-9 | Rejected applications create no enrollment or waitlist entry; a learner may apply again after rejection or voluntary drop, subject to active enrollment/waitlist duplicate checks. |
| INV-10 | No state transition changes enrollment, waitlist, or seat availability outside one atomic operation. |
| INV-11 | Existing eligible waitlisted learners have priority over new eligible applicants whenever seats are available. |
| INV-12 | A canceled ineligible waitlist registration is removed; later eligibility requires a fresh application with a new queue position. |
| INV-13 | A learner cannot be enrolled and waitlisted at the same time. |
| INV-14 | Application validation completes before promotion side effects; invalid, ineligible, and duplicate requests do not trigger unrelated promotion. |
| INV-15 | Enrollment, waitlist cancellation, promotion, and the new applicant's resulting outcome are committed atomically; failure leaves the pre-operation state intact. |

INV-4 is the consistent application of the same eligibility rule; it may require the implementation to recalculate eligibility at promotion time if learner prerequisite data can change.

## Non-Functional Requirements

- **Data consistency:** maintain the invariant set after every operation.
- **Transaction safety:** mutate enrollment and waitlist together, or fail as a no-partial-update operation.
- **Concurrency:** serialize complete registration operations that inspect or mutate shared state using one synchronization boundary; reads use that boundary or a consistent snapshot. Verify final-seat contention and concurrent duplicate drops.
- **Error handling:** return clear domain outcomes rather than silent success or generic exceptions.
- **Maintainability:** small, explicit domain/service boundaries and readable state transitions.
- **Testability:** state-based tests and focused operation tests using existing conventions; no infrastructure-only tests.
- **Readability:** proportionate design, no extra abstraction or policy engine.
- **Configuration safety:** validate required course-specific settings before making registration operations available; report startup errors clearly.

## Acceptance Criteria Traceability

| Acceptance Criterion | Requirement(s) | Planned Verification |
|---|---|---|
| 1. Available eligible enrollment | FR-1, FR-2, INV-1, INV-2 | Unit/integration enrollment tests |
| 2. Full eligible waitlist; duplicate prevention | FR-3, FR-4, INV-3, INV-8 | Capacity/waitlist unit tests |
| 3. Drop and FIFO promotion | FR-5, FR-6, INV-5, INV-6, INV-10 | Drop/promotion tests |
| 4. Ineligible learner policy | FR-2, FR-7, INV-4, INV-5 | Prerequisite/front-of-queue tests |
| 5. Invalid/repeated drop safety | FR-8, FR-9, INV-6, INV-7 | Invalid-drop state assertions |
| 6. Required test coverage/concurrency | FR-10 | Project test specification including final-seat contention and concurrent duplicate-drop tests |
| 7. AI use record and independent verification | FR-11 | AI usage record and verification log |
| 8. Externalized course configuration | FR-12 | Startup validation, configured-offering, prerequisite, and restart-lifecycle tests |
| 9. Approved technical baseline | A-1 through A-5 | Java 21 build/runtime, Maven/JUnit, service/CLI separation, result mapping, synchronization, and in-memory restart tests |

Application/enrollment lifecycle, prerequisite matching, ineligible-waiter cancellation, eligible-waiter priority, vacant-seat Option A, and the Java/service/CLI/build/result/concurrency/persistence baseline are approved project-owner decisions. Their details are recorded in `03-assumptions-and-decisions.md`; behavioral scenarios are listed in `05-acceptance-test-matrix.md`.

## Scope Boundaries

- One offering only.
- No catalog, multi-term model, authentication, frontend, payments, deployment, REST/HTTP API, or database.
- No configurable waitlist policy.
- No configurable eligibility algorithm or general-purpose configuration management platform; only course-specific offering data is externalized.
- Predefined learner prerequisite state must be injected or modeled in the smallest existing/specified data representation.

The approved technical baseline is documented in `03-assumptions-and-decisions.md`.

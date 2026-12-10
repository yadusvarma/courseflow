# 01 - Requirements Analysis

## Functional Requirements

| ID | Requirement | Requirement Basis / Traceability |
|---|---|---|
| FR-1 | Allocate an available seat to an eligible applicant after applying existing-waiter priority. | Available-capacity enrollment for an eligible learner is source-derived (AC-1). Giving existing eligible waiters priority over a new applicant is the D-5 owner extension; vacant-seat handling is D-6. |
| FR-2 | Reject an application if the learner does not satisfy the offering's stated prerequisite rule. | Prerequisite-based eligibility is source-derived (AC-1, AC-4). Prerequisite-ID sets and ALL semantics are the D-3 owner assumption, not source-defined. |
| FR-3 | Add an eligible applicant to the waitlist once when no seat can be allocated. | Full-capacity waitlisting and one-time registration/duplicate prevention are source-derived (AC-2). Application terminology and the skip policy are elaborated by D-1/D-4. |
| FR-4 | Prevent more than one active enrollment and prevent duplicate active waitlist registration; allow new applications after rejection or voluntary drop. | Duplicate prevention is source-derived (AC-2), and the source says a learner may enroll only once. D-2 interprets that ambiguous wording as at most one active enrollment, permitting a fresh application after voluntary drop; D-1 covers reapplication after rejection. |
| FR-5 | Drop an active enrollment and make its seat available for waitlist processing. | Dropping and promotion after a seat opens are source-derived (problem statement, AC-3). |
| FR-6 | Promote the earliest eligible waitlisted learner when a seat is available and apply the documented ineligible-waiter policy. | Earliest-eligible FIFO promotion is source-derived (AC-3/AC-4). Permanent cancellation/removal of an ineligible waiter and continuation after removal are the D-4 owner interpretation. |
| FR-7 | Apply the approved ineligible-learner cancellation policy consistently. | The source requires a consistent skip-or-retain policy (AC-4); permanent removal and a fresh queue position on later application are D-4 owner policy details. |
| FR-8 | Return clear results for invalid requests, ineligible applications, duplicate active registrations, and repeated drops. | Clear handling of invalid requests and duplicate drops is source-derived (AC-5). Explicit status/result representation is the A-3 owner engineering decision. |
| FR-9 | Leave state unchanged after invalid or failed operations; a rejected application must not create an enrollment or waitlist entry. | AC-5 source-requires invalid operations not corrupt enrollment, capacity, or waitlist state. No unrelated promotion, pruning, or other mutation, plus staged atomic rollback, are stronger owner-selected isolation safeguards (INV-14/15; TC-25/26). |
| FR-10 | Provide focused tests for available/full capacity, duplicates, FIFO, prerequisites, and invalid/repeated drops. | The core test coverage is source-derived (AC-6). AC-6's concurrency clause is conditional on a supplied starter using concurrent requests; TC-17–TC-19 instead verify supplementary owner decision A-4. |
| FR-11 | Record AI engineering activity and how resulting work was verified. | Source-derived (AC-7): record prompts, relevant response/summary, acceptance/edit/rejection, and verification. |
| FR-12 | Load course offering identity, capacity, and required prerequisite IDs from an external configuration file; validate them before accepting registration operations. Required prerequisite IDs are not hardcoded in Java source. | Supplementary project-owner decision D-7, not a source requirement. |

## Course-Registration System Model

The source establishes the one-offering registration workflow and permits an in-memory prototype when there is no starter. The project owner selected a model with offering capacity, required prerequisite set, active enrollment set, and ordered waitlist. Offering identity/capacity/prerequisite configuration, learner prerequisite data, application-versus-enrollment terminology, and no rejected-application history are implementation choices or assumptions documented in `03-assumptions-and-decisions.md`.

The source allows a small service or CLI fallback if no starter exists. The project owner selected a registration service as the business boundary and a minimal thin CLI as its demonstration interface. No catalog, REST API, HTTP server, or web framework is in scope.

## Configuration and Eligibility

The source requires prerequisite-based eligibility and explicitly expects the candidate to state assumptions; it does not define prerequisite representation, ALL versus ANY semantics, or the source of learner completion data. The project owner selected a set of prerequisite IDs for the offering and a set of completed IDs supplied as prototype input; all configured IDs must be present. The prototype does not integrate with an authoritative academic record system (D-3).

External Java `.properties` configuration, startup validation details, immutable once-per-process configuration, and restart behavior are project-owner decision D-7, not assessment requirements. Java 21, Maven Wrapper, JUnit 5, and pinned tool versions are additional technical choices A-1; the source does not prescribe that technical baseline.

## Enrollment Workflow

The source requires eligible enrollment when capacity remains, and waitlisting when full (AC-1/AC-2). The following ordering details implement owner decisions D-1 through D-6:

1. Validate the request and learner identity.
2. Check whether the learner is already enrolled or waitlisted.
3. Validate prerequisite eligibility against the full required prerequisite set.
4. If validation fails, reject the application without mutating state or triggering promotion. AC-5 requires safe, non-corrupting invalid operations; preventing unrelated promotion/pruning is the stronger owner-selected isolation rule (TC-25).
5. For a valid, eligible request, process available seats and existing waiters:
   - Existing eligible waitlisted learners have priority over the new applicant under D-5; the source explicitly requires FIFO among waitlisted learners, not this new-applicant ordering.
   - While a seat is available, examine waitlisted learners in FIFO order. The source requires selecting the earliest eligible learner; D-4 interprets skipping an ineligible entry as permanently removing its registration.
   - If no eligible waiter remains, the new eligible applicant may use a vacant seat under D-6. This resolves an unspecified scenario and is consistent with the source available-capacity criterion, but is not a named source policy.
   - If no seat remains after waiter processing, append the new applicant to the waitlist once; otherwise allocate a seat to the applicant.

AC-5 requires invalid requests and duplicate drops to be clear and non-corrupting. The owner selected the stronger rule that invalid, duplicate, and ineligible application requests cause no unrelated promotion, queue pruning, or other mutation; see INV-14 and TC-25.

## Drop Workflow

The source requires dropping an enrolled learner and handling the opened seat according to the defined FIFO/eligibility policy (AC-3/AC-4). Under the selected owner policy:
1. Validate that the learner is currently enrolled.
2. Remove the learner atomically from the enrolled set.
3. Examine the waitlist in FIFO order, cancel and remove each learner found ineligible, then promote the earliest remaining eligible learner if one exists. FIFO/earliest eligible is source-derived; permanent removal is D-4.
4. Remove the promoted learner from the waitlist and add them to active enrollment in the same atomic state transition.
5. If no eligible waiter remains, leave the seat available for a later eligible applicant.

Repeated, unknown, or otherwise invalid drops return an explicit failure and no mutation.
A learner who voluntarily drops may submit a new application later, with no prior enrollment or waitlist priority under D-2. This is the project owner's interpretation of "a learner may enroll only once"; the source could also be read as a lifetime restriction.

## Promotion and Eligibility

- Check eligibility when an application is submitted and immediately before promotion.
- If an existing waitlist entry is found ineligible at promotion time, cancel/remove that entry and continue scanning in FIFO order. The source requires a skip-or-retain policy; permanent removal and no preserved queue position are D-4 owner interpretation.
- Promote the earliest remaining eligible learner (source AC-3/AC-4). Existing eligible waitlisted learners have priority over a new eligible applicant under D-5.
- If no eligible waiter can use the vacancy, a new eligible applicant may take it under D-6; this is an owner interpretation consistent with available-capacity enrollment.
- If a canceled learner later becomes eligible, they must submit a fresh application and receive a new queue position.
- Application validation (request/identity, active enrollment or waitlist duplicate, then prerequisites) precedes promotion side effects. Invalid, ineligible, or duplicate requests do not trigger unrelated promotion.

## Business Rules and Invariants

The invariant IDs are retained for cross-document references. Their contents include both source-derived safeguards and project-owner interpretations/engineering choices; the basis column distinguishes them.

| ID | Invariant | Basis |
|---|---|---|
| INV-1 | A learner has at most one active enrollment in the offering at a time; after a voluntary drop, a new eligible application may create a later active enrollment. | Source says "may enroll only once"; active-only/reapplication interpretation is D-2. |
| INV-2 | Enrollment count never exceeds offering capacity. | Source capacity/enrollment requirement (AC-1). |
| INV-3 | The waitlist contains no duplicate learner entries. | Source duplicate prevention (AC-2). |
| INV-4 | Only eligible learners may be enrolled or admitted to the waitlist; eligibility is checked on application and immediately before promotion. | Eligibility is source-derived (AC-1/AC-4); set/ALL semantics are D-3 and check timing is an implementation decision. |
| INV-5 | Promotion examines the waitlist in FIFO order, cancels/removes entries found ineligible, and promotes the earliest remaining eligible learner. | Earliest eligible FIFO promotion is source-derived (AC-3/AC-4); permanent cancellation/removal is D-4. |
| INV-6 | Dropping removes the learner's active enrollment and does not remove other waitlist entries except those found ineligible during the required promotion scan. | Drop/promotion and no-corruption behavior are source-derived (AC-3/AC-5); the scan's cancellation detail is D-4. |
| INV-7 | A failed or invalid operation leaves all affected state unchanged. | Source requires no corruption (AC-5); strict unchanged-state behavior is the stronger owner isolation/atomicity safeguard. |
| INV-8 | A learner cannot be actively enrolled and waitlisted for the same offering at the same time. | Derived duplicate/state-consistency rule for AC-2; implemented lifecycle detail is owner-selected. |
| INV-9 | Rejected applications create no enrollment or waitlist entry; a learner may apply again after rejection or voluntary drop, subject to active enrollment/waitlist duplicate checks. | Application lifecycle is D-1; post-drop interpretation is D-2. |
| INV-10 | No state transition changes enrollment, waitlist, or seat availability outside one atomic operation. | Project-owner atomicity engineering safeguard. |
| INV-11 | Existing eligible waitlisted learners have priority over new eligible applicants whenever seats are available. | Project-owner extension D-5; source requires FIFO among waiters only. |
| INV-12 | A canceled ineligible waitlist registration is removed; later eligibility requires a fresh application with a new queue position. | Project-owner interpretation D-4 of the source's skip option. |
| INV-13 | A learner cannot be enrolled and waitlisted at the same time. | Project-owner state-consistency invariant supporting duplicate prevention. |
| INV-14 | Application validation completes before promotion side effects; invalid, ineligible, and duplicate requests do not trigger unrelated promotion. | Stronger owner-selected request-isolation safeguard, beyond AC-5's no-corruption rule. |
| INV-15 | Enrollment, waitlist cancellation, promotion, and the new applicant's resulting outcome are committed atomically; failure leaves the pre-operation state intact. | Project-owner atomicity/rollback safeguard; source AC-6 only conditionally refers to preserving an existing starter pattern. |

INV-4 is the consistent application of the same eligibility rule; it may require the implementation to recalculate eligibility at promotion time if learner prerequisite data can change.

## Non-Functional Requirements and Engineering Decisions

- **Data consistency:** maintain source-derived and owner-selected invariants after every operation.
- **Transaction safety:** AC-5 requires no corruption; the project owner additionally selected all-or-nothing state transitions and rollback on failure.
- **Concurrency:** AC-6 only requires preserving an existing concurrency pattern and a focused concurrency test where practical if the supplied starter uses concurrent requests. Initial discovery found no starter or concurrency mechanism. The owner nevertheless selected A-4's shared in-process operation synchronization as an additional safeguard; TC-17–TC-19 are supplementary verification, not source acceptance criteria.
- **Error handling:** AC-5 requires clear outcomes for invalid requests and duplicate drops; explicit typed result mapping is A-3.
- **Maintainability/readability:** small, explicit domain/service boundaries and readable state transitions are owner-selected engineering priorities.
- **Testability:** source AC-6 requires focused behavior tests; state-based and service-level organization is the selected test approach.
- **Configuration safety:** validate required course-specific settings before making registration operations available; report startup errors clearly. This is owner decision D-7.

## Acceptance Criteria Traceability

The following are exactly the seven acceptance criteria in the source assessment. No supplementary engineering choice is an additional source acceptance criterion.

| Source Acceptance Criterion | Assessment wording | Requirement(s) | Verification |
|---|---|---|---|
| AC-1 | Enrollment succeeds when capacity remains and the learner satisfies the stated prerequisite rule. | FR-1, FR-2, INV-1, INV-2, INV-4 | TC-01, TC-06 |
| AC-2 | When full, an eligible learner joins the waitlist once; duplicate enrollment requests do not create duplicate records. | FR-3, FR-4, INV-3, INV-8 | TC-02, TC-03, TC-04 |
| AC-3 | Dropping an enrolled learner opens a seat and promotes the earliest eligible waitlisted learner according to the documented eligibility policy. | FR-5, FR-6, INV-5, INV-6 | TC-07, TC-08 |
| AC-4 | An ineligible learner is not enrolled or promoted. The documented policy for skipping or retaining that learner is applied consistently. | FR-2, FR-6, FR-7, INV-4, INV-5 | TC-05, TC-09, TC-10 |
| AC-5 | Invalid requests and duplicate drops return clear results without corrupting enrollment, capacity, or waitlist state. | FR-8, FR-9, INV-6, INV-7 | TC-12, TC-13, TC-14 |
| AC-6 | Tests cover available capacity, full capacity, duplicate requests, FIFO promotion, prerequisite failure, and invalid or repeated drops. If the starter uses concurrent requests, preserve its transaction or locking pattern and add a focused concurrency test where practical. | FR-10 | TC-01–TC-15; concurrency condition applies only if the starter uses concurrent requests. |
| AC-7 | Use AI for at least one engineering activity. Record the prompts used, relevant AI response or summary, whether suggestions were accepted, edited, or rejected, and how the resulting work was verified. | FR-11 | AI usage record and delivery documentation |

## Supplementary Project-Owner Decisions and Technical Verification

These items document owner assumptions/decisions and the tests selected to verify them; they are not additions to the source acceptance criteria.

| Decision | Owner-selected behavior or technical choice | Related requirements/invariants | Verification |
|---|---|---|---|
| D-1 | Distinguish application requests from active enrollment; rejected applications create no registration and may be retried. | FR-3/4, INV-8/9 | TC-05, TC-11, TC-25 |
| D-2 | Interpret "may enroll only once" as at most one active enrollment; a voluntary drop permits a fresh application without prior priority. | FR-4, INV-1/9 | TC-03, TC-24 |
| D-3 | Use prerequisite-ID sets and require ALL offering prerequisites; check at application and before promotion. | FR-2, INV-4 | TC-05, TC-06, TC-11, TC-22, TC-23 |
| D-4 | Skip by permanently removing an ineligible waiter; later application receives a new queue position. | FR-6/7, INV-5/12 | TC-09, TC-10, TC-22, TC-23 |
| D-5 | Give existing eligible waiters priority over new eligible applicants. | FR-1/6, INV-11 | TC-20 |
| D-6 | Permit a new eligible applicant to use vacant capacity when no eligible waiter remains (Option A). | FR-1, INV-2 | TC-10, TC-21 |
| D-7 | Externalize offering configuration and validate/reload it only at startup. | FR-12 | TC-27–TC-35 |
| A-1 | Java 21/Maven/JUnit technical baseline. | Technical verification | TC-36 |
| A-2/A-3 | Thin service/CLI boundary and explicit result mapping. | FR-8 | TC-16, TC-37, TC-38 |
| A-4 | Add shared in-process synchronization despite no starter concurrency pattern. | INV-2/3/7/8/10 | TC-17–TC-19 |
| A-5 | Keep registration state in memory and volatile across restart. | Persistence limitation | TC-39 |

## Scope Boundaries

- One offering only.
- No catalog, multi-term model, authentication, frontend, payments, deployment, REST/HTTP API, or database.
- No configurable waitlist policy.
- No configurable eligibility algorithm or general-purpose configuration management platform; only course-specific offering data is externalized.
- Predefined learner prerequisite state must be injected or modeled in the smallest existing/specified data representation.

The approved technical baseline is documented in `03-assumptions-and-decisions.md`.

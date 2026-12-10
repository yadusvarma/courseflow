# 05 - Project Test Specification

## Test Classification

JUnit 5/Jupiter is the project-owner's A-1 test-framework choice, not a source requirement. This matrix originated as the implementation test specification; it is not a claim that tests had run when it was written. Implementation verification is recorded in AI Entry 7, with targeted lifecycle and reachability corrections in AI Entry 8.

| Test | Level | Scenario / Preconditions | Inputs | Expected Result | State Change | Invariant |
|---|---|---|---|---|---|---|
| TC-01 | Unit | Capacity 2, learner eligible, offering empty. | Enroll learner A. | `ENROLLED`. | Enrolled count = 1. | INV-1, INV-2, INV-4 |
| TC-02 | Unit | Capacity 2, offering has 2 eligible learners. | Enroll eligible learner C. | `WAITLISTED`. | Waitlist appends C once. | INV-2, INV-3, INV-8 |
| TC-03 | Unit | Learner has an active enrollment. | Submit another application for the learner. | Return `DUPLICATE_ENROLLMENT`. | Active enrollment unchanged; no waitlist entry. | INV-1, INV-7, INV-8 |
| TC-04 | Unit | Eligible learner already has an active waitlist registration. | Submit another application while full. | Return `DUPLICATE_WAITLIST`. | No duplicate entry or state change. | INV-3, INV-7, INV-13 |
| TC-05 | Unit | Learner lacks at least one required prerequisite. | Submit application. | Return `INELIGIBLE`, including missing prerequisite IDs where practical. | No enrollment or waitlist entry; no unrelated promotion. | INV-4, INV-7, INV-9, INV-14 |
| TC-06 | Unit | Learner prerequisite set contains every offering requirement. | Submit application. | Eligibility check passes; seat/waitlist outcome follows capacity and waiter priority. | Only the eligible application path may mutate registration state. | INV-4 |
| TC-07 | Unit | Enrolled learner drops successfully. | Drop learner A. | Return `DROPPED`; include promoted learner ID if promotion occurs. | A removed; seat opens; one eligible promotion where available. | INV-6, INV-10 |
| TC-08 | Unit | Full offering, waitlist C, D, E in FIFO. | Drop enrolled learner A. | Return `DROPPED` and identify C as promoted. | C moves from waitlist to enrollment. | INV-5 |
| TC-09 | Unit | Waitlist contains ineligible C before eligible D. | Open a seat and process promotion. | Cancel/remove C, continue scanning, and promote D. | C's waitlist registration is removed; D moves to active enrollment; relative order of remaining entries is preserved. | INV-4, INV-5, INV-12, INV-13 |
| TC-10 | Unit | Waitlist entries are all ineligible when a seat opens. | Drop an enrolled learner. | Cancel/remove each ineligible registration; no promotion occurs. | Dropped learner is removed; waitlist becomes empty; seat remains available for a later eligible applicant. | INV-2, INV-4, INV-6, INV-10, INV-12 |
| TC-11 | Unit | Earlier application was rejected for missing prerequisites; learner later completes them. | Submit a fresh application. | Fresh application is evaluated normally and may enroll or waitlist based on capacity and priority. | Rejected attempt created no registration; only fresh successful outcome changes state. | INV-4, INV-9 |
| TC-12 | Unit | Known learner is not enrolled. | Drop that learner. | Return `NOT_ENROLLED` with a clear result. | No state change. | INV-6, INV-7 |
| TC-13 | Unit | Same learner dropped twice. | Drop once, then repeat. | First returns `DROPPED`; second returns `NOT_ENROLLED`. | Second call causes no state change. | INV-6, INV-7 |
| TC-14 | Unit | Invalid null/empty/missing identity. | Invalid enrollment/drop request. | Return `INVALID_REQUEST`. | No state change. | INV-7 |
| TC-15 | Unit/integration | Multiple operations in sequence. | Enroll, duplicate enroll, fill, waitlist, duplicate waitlist, drop. | State remains consistent after each result. | Final count and waitlist match invariants. | All |
| TC-16 | Integration | Thin CLI demonstration over the registration service. | Use CLI to enroll, fill capacity and waitlist, drop, and inspect status. | CLI displays service outcomes and current enrollment/waitlist status; business decisions are tested independently through service tests. | State is process-local. | All |
| TC-17 | Concurrency | Two eligible learners compete concurrently for the final seat. | Submit both applications through the shared registration service. | At most one returns `ENROLLED`; the other receives the valid full-capacity outcome, usually `WAITLISTED`; no intermediate state is visible. | Enrollment count never exceeds capacity; no duplicate enrollment/waitlist entries. | INV-2, INV-3, INV-7, INV-8, INV-10 |
| TC-18 | Concurrency | Two drop requests for the same learner execute concurrently. | Concurrent identical drops through the service. | Exactly one returns `DROPPED`; the other returns `NOT_ENROLLED`. | Exactly one drop/promotion transition occurs; no partial state is visible. | INV-6, INV-7, INV-10 |
| TC-19 | Concurrency | Concurrent drop and enrollment for overlapping transitions. | Drop and enroll through the shared synchronization boundary. | Final count never exceeds capacity; waitlist consistency is preserved and no partial state is visible. | Validly serialized outcome. | INV-2, INV-3, INV-8, INV-10 |
| TC-20 | Unit | Offering is full with A and B enrolled and eligible C waitlisted. Under public service operations, a committed vacancy with an eligible waiter is unreachable: successful drops and valid applications reconcile eligible waiters before commit. | Drop A, then apply eligible learner D. | The drop promotes C before returning; D is subsequently waitlisted. | C is enrolled, D is appended once, and no existing waiter is bypassed. The test verifies reachable immediate-reconciliation behavior, not an artificial vacancy-plus-waiter state. | INV-2, INV-3, INV-5, INV-8, INV-11, INV-15 |
| TC-21 | Unit | Offering is full, A is enrolled, and B is waitlisted; B subsequently becomes ineligible because their completed prerequisites no longer satisfy the offering requirements. | Drop A, then submit a valid application from eligible learner C. | Dropping A removes ineligible B during waitlist reconciliation; with no eligible waiter, the seat remains vacant. C then enrolls in that seat under D-6, Option A. | A is not enrolled; B is neither enrolled nor waitlisted; C is enrolled; the waitlist is empty and no seat remains vacant. | INV-2, INV-4, INV-8, INV-12 |
| TC-22 | Unit | A waitlisted learner's prerequisite data has changed so they are ineligible immediately before promotion; another eligible learner is later in FIFO order. | Trigger a promotion check after a seat opens. | Cancel/remove the now-ineligible learner and promote the earliest remaining eligible learner. | Ineligible learner loses old queue position; eligible learner enrolls. | INV-4, INV-5, INV-12 |
| TC-23 | Unit | A waitlisted learner is canceled after being found ineligible, then later completes prerequisites. | Submit a fresh application after eligibility is restored, with other waiters already queued. | Accept the fresh application according to current capacity; if waitlisted, append at the tail. | No old queue position is restored; no duplicate entry. | INV-3, INV-4, INV-12, INV-13 |
| TC-24 | Unit | Learner voluntarily drops an active enrollment, then reapplies. | Drop, then submit a fresh eligible application. | Treat reapplication as a new request with no previous enrollment priority. | If seat is available after existing waiters, enroll; otherwise append to waitlist tail. | INV-1, INV-5, INV-9, INV-11 |
| TC-25 | Unit/integration | Offering is full with A enrolled and eligible B waitlisted, a reachable state. A vacancy with an eligible waiter cannot persist after a successful public transition because drop and valid-application operations reconcile the queue before commit. | Submit invalid and ineligible requests plus duplicate applications for A and B. | Return each request outcome without changing enrollment or triggering queue promotion. | Enrollment and the eligible waitlist remain exactly unchanged. | INV-7, INV-9, INV-14 |
| TC-26 | Unit/integration | A promotion failure is deliberately injected during a drop/promotion operation. | Drop an enrolled learner while injecting a recoverable failure when promoting the selected waitlisted learner. | The operation returns `OPERATION_FAILED`. | The learner being dropped remains actively enrolled; the waitlist remains unchanged; no partial drop, cancellation, or promotion is committed; capacity and registration invariants remain intact. | INV-1, INV-2, INV-3, INV-7, INV-8, INV-10, INV-15 |
| TC-27 | Unit/integration | A complete properties file contains a valid offering ID, positive capacity, and required prerequisite IDs. | Load the configuration and initialize application startup through the startup factory. | Configuration loads successfully and the offering is initialized with the configured ID, capacity, and prerequisite set. | Registration service is created only after configuration validation succeeds. | FR-12 |
| TC-28 | Unit | Offering has configured prerequisite IDs; learner completed all of them. | Submit an eligible learner application. | Eligibility passes and the normal capacity/waitlist rules apply. | Registration follows the configured offering. | INV-4, FR-12 |
| TC-29 | Unit | Offering has multiple configured prerequisite IDs; learner lacks at least one. | Submit learner application. | Application is rejected as ineligible. | No enrollment or waitlist registration is created. | INV-4, INV-7, INV-9, FR-12 |
| TC-30 | Integration | Two configuration fixtures specify different prerequisite-ID sets. | Start the application separately with each fixture and submit learners whose completed IDs distinguish the sets. | Eligibility outcome follows each fixture's required IDs without Java source changes. | Each process uses the configuration loaded at its startup. | INV-4, FR-12 |
| TC-31 | Startup | Required external configuration file is missing. | Start the application with the file unavailable. | Clear startup failure identifies the missing configuration; service is not available. | No offering or registration service is initialized. | FR-12 |
| TC-32 | Startup | Course ID is missing/invalid, or capacity is missing, malformed, zero, or negative. | Start with each invalid fixture. | Clear startup failure identifies the invalid required setting. | No invalid offering or registration service is initialized. | FR-12 |
| TC-33 | Startup | Required-prerequisite property is missing or contains malformed IDs, such as a blank item in a non-empty comma-separated list. | Start with invalid prerequisite fixtures. | Clear startup failure identifies the malformed or missing required setting. | No invalid offering or registration service is initialized. | FR-12 |
| TC-34 | Startup | Required-prerequisite property is present but empty for an offering with no prerequisites. | Load configuration and initialize the offering. | Configuration is accepted; learners pass the prerequisite check because the required set is empty. | Offering initializes with an empty prerequisite set. | FR-12 |
| TC-35 | Lifecycle | A temporary properties file is loaded through the application startup factory; the file is modified while that service remains running. | Enroll ALPHA under COURSE-101/capacity 1/JAVA-101; change the file to COURSE-102/capacity 2/SQL-101; submit learners distinguishing the old and new prerequisites. | Existing service retains COURSE-101, capacity 1, and JAVA-101 eligibility; SQL-101 alone remains ineligible. | No live reload occurs; its original enrollment and waitlist remain associated with the original configuration. | FR-12 |
| TC-36 | Compatibility verification | Maven Wrapper, compiler, tests, and application are configured for the approved Java baseline. | Run `.\mvnw.cmd -B clean verify` under JDK 21 and inspect compiler release configuration and generated bytecode/API compatibility. Optionally repeat under JDK 23. | Complete suite passes on JDK 21; `maven.compiler.release=21` and `--release 21` are effective. Optional JDK 23 build retains release 21. | No Java 22/23 APIs, language features, preview features, or bytecode are used. Actual verification evidence is recorded in the AI usage log. | A-1 |
| TC-37 | Unit/integration | Registration service is callable independently of the CLI; CLI is the thin demonstration adapter. | Verify service operation tests directly, then run CLI enrollment, waitlist, drop, and status scenario. | Business rules are verified without CLI I/O; CLI delegates operations and displays returned results/status without applying its own business rules. | Service invariants remain consistent. | A-2 |
| TC-38 | Unit | Business outcomes include normal registration, rejection, duplicate, drop, no-enrollment, and recoverable atomic failure cases. | Exercise service outcomes, including successful drop with promotion and ineligible application. | Each outcome maps to its specified `RegistrationStatus`; drop includes promoted learner ID when applicable; ineligible result includes missing IDs where practical; injected rollback failure returns `OPERATION_FAILED` as in TC-26. | No unexpected exception is swallowed or converted to a normal business result. | A-3, INV-7, INV-15 |
| TC-39 | Restart/lifecycle | A temporary external properties file is changed after a first service startup that has created enrollment and waitlist state. | Create a new service through the same startup factory using the changed file. | New startup loads the updated course ID, capacity, and prerequisite set and begins with empty enrollment and waitlist state. New eligibility follows the reloaded prerequisite set. | Configuration persists externally and registration state is process-local. | A-5, D-7 |

## Invalid/Failed Operation Assertions

Every invalid test should assert:

- Enrollment count equals its pre-operation value.
- Waitlist entries and order equal their pre-operation value.
- Offering capacity remains unchanged.
- No duplicate or partial promoted entry exists.
- Outcome clearly identifies why it failed.

## Source Assessment Acceptance Criteria Mapping

The assessment contains exactly seven acceptance criteria, AC-1 through AC-7. The following table maps only those source criteria; supplementary checks are listed separately below.

| Source Acceptance Criterion | Test IDs / Evidence |
|---|---|
| AC-1: Available capacity and stated prerequisite rule | TC-01, TC-06 |
| AC-2: Full-capacity waitlisting and duplicate prevention | TC-02, TC-03, TC-04 |
| AC-3: Drop opens a seat and promotes earliest eligible waiter | TC-07, TC-08 |
| AC-4: Ineligible learner not enrolled/promoted; selected policy applied consistently | TC-05, TC-09, TC-10, TC-22, TC-23 |
| AC-5: Invalid requests and duplicate drops are clear and non-corrupting | TC-12, TC-13, TC-14 |
| AC-6: Required core tests; conditional concurrency clause applies only if the starter uses concurrent requests | TC-01 through TC-15; A-4 concurrency tests are supplementary because discovery found no starter concurrency pattern. |
| AC-7: AI engineering activity and verification record | `07-ai-usage-record.md` and project delivery documentation |

## Supplementary Project-Owner Decision and Engineering Verification Mapping

These tests verify assumptions and technical decisions selected for this implementation. They are useful coverage, not additional assessment acceptance criteria.

| Supplementary decision / engineering objective | Test IDs |
|---|---|
| D-5 existing eligible waiter priority; D-6 vacant-seat Option A | TC-20, TC-21 |
| D-2 active-enrollment interpretation and reapplication after drop | TC-24 |
| D-3 prerequisite-set representation and ALL semantics | TC-05, TC-06, TC-11, TC-22, TC-23 |
| D-4 permanent cancellation/removal and new queue position | TC-09, TC-10, TC-22, TC-23 |
| Stronger request-isolation/no unrelated promotion safeguard | TC-25 |
| Atomic staged rollback safeguard | TC-26 |
| D-7 external configuration and configured prerequisite/lifecycle behavior | TC-27 through TC-35 |
| A-1 Java 21 compatibility | TC-36 |
| A-2/A-3 service/CLI separation and explicit result mapping | TC-16, TC-37, TC-38 |
| A-4 in-process concurrency safeguard | TC-17 through TC-19 |
| A-5 volatile registration state across restart | TC-39 |

## Recommended Test Structure

Unit tests should isolate:

- Eligibility.
- Duplicate checks.
- Capacity checks.
- Waitlist FIFO, cancellation of newly ineligible entries, and continued scanning.
- Atomic state changes.

Integration tests should:

- Exercise a sequence of public service operations.
- Verify final state and reported outcomes.
- Demonstrate the CLI or service entry point.

The project owner selected in-process synchronization under A-4 even though no starter concurrency pattern was found. TC-17 through TC-19 verify this supplementary decision; they are not unconditionally required by source AC-6.

## Project-Owner Decision Coverage

| Approved Decision | Test Cases |
|---|---|
| Application differs from enrollment; rejected applications create no registration and may be retried after eligibility changes. | TC-05, TC-11, TC-25 |
| At most one active enrollment; voluntary drop permits a fresh application without prior priority. | TC-03, TC-24 |
| Set-based prerequisite eligibility is checked on application and promotion. | TC-05, TC-06, TC-11, TC-22, TC-23 |
| Ineligible waitlist registrations are canceled/removed and scanning continues; later application receives a new position. | TC-09, TC-10, TC-22, TC-23 |
| Existing eligible waiters take priority over new eligible applicants. | TC-20 |
| Invalid, duplicate and ineligible applications do not trigger unrelated waitlist reconciliation or state changes. | TC-25 |
| Approved vacant-seat Option A allows a new eligible applicant to use capacity when no eligible waiter remains. | TC-10, TC-21 |
| D-7 externalizes offering identity, capacity, and prerequisite IDs; startup validates configuration, eligibility requires all configured IDs, and changes take effect after restart. | TC-27 through TC-35 |

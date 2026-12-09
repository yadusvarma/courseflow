# 03 - Assumptions and Decisions

## Confirmed Source Requirements

The following requirements originate from the source requirements brief:

- Exactly one course offering is in scope.
- A learner may not be enrolled more than once in the same offering at the same time.
- Full capacity moves an eligible learner to a waitlist.
- A seat opened by dropping an enrolled learner triggers promotion.
- Promotion uses the earliest eligible waitlisted learner.
- Ineligible learners must not be enrolled or promoted.
- Invalid and duplicate operations must remain safe and clear.
- Required tests include capacity, duplicates, FIFO promotion, prerequisites, and invalid/repeated drops.
- Concurrent behavior matters if the implementation environment exposes concurrent requests.
- AI-assisted engineering activity and independent verification must be documented.
- No frontend, catalog, payments, identity integration, multi-term registration, deployment, or database infrastructure is required.

The source brief file was not available at its recorded repository path during the latest inspection. The source-derived summary above is retained from earlier repository review; the project-owner decisions below are the authoritative resolution of the identified business ambiguities.

## Approved Project-Owner Decisions

| ID | Decision | Approved Rule |
|---|---|---|
| D-1 | Application versus enrollment | An application is a learner's request to join; enrollment is allocation of a seat. A request may be rejected or waitlisted without becoming an enrollment. A learner may apply multiple times over time. An ineligible rejection creates no enrollment or waitlist entry and does not prevent a later fresh application. |
| D-2 | Active enrollment limit | A learner may have at most one active enrollment at a time, not a lifetime enrollment. After voluntary drop, a fresh eligible application is allowed and receives no prior priority. |
| D-3 | Prerequisite model | The offering has a set of required prerequisite IDs; the learner has completed prerequisite IDs. Eligibility requires every offering prerequisite to be in the learner's completed set. Check on application and immediately before promotion. |
| D-4 | Waitlist admission and promotion safeguard | Only eligible learners may join the waitlist. If a queued learner is found ineligible immediately before promotion, cancel and remove that waitlist registration, then continue through the queue in FIFO order. Later eligibility requires a fresh application and new queue position. |
| D-5 | Existing-waiter priority | Existing eligible waitlisted learners have priority over new applicants. Validate a new application before any promotion side effect. Promote the earliest eligible waiter first; then evaluate the new applicant against remaining capacity. |
| D-6 | Vacant seat with no eligible waiter | Select Option A: if no eligible waiter can be promoted, a new eligible applicant may take the vacant seat. Do not reserve empty capacity indefinitely for ineligible waitlist entries. Option B is not applicable. |
| D-7 | Externalized course configuration | Course-specific offering identity, capacity, and required prerequisite IDs are maintained outside application source code in an external Java `.properties` file. Load and validate it at startup; changes require restart. The eligibility algorithm remains fixed and requires all configured prerequisite IDs. |

### D-7 — Externalized course configuration

Course-specific configuration must be maintained outside application source code in an external configuration file.

The configuration must support, at minimum:

- Course offering identifier.
- Course capacity.
- Required prerequisite IDs.

Use a Java `.properties` file as the proposed format, for example `config/courseflow.properties`:

```properties
course.id=COURSE-101
course.name=Java Fundamentals
course.capacity=3
course.required-prerequisites=JAVA-101,SQL-101
```

The sample values are illustrative; `course.name` is an optional descriptive example, not a required field in the minimum configuration. The application loads and validates the configuration at startup. Changing capacity or prerequisite IDs does not require Java source changes or recompilation, but requires restarting the process.

The prerequisite IDs are configurable data; the eligibility algorithm is not. A learner is eligible only when their completed prerequisite set contains every required prerequisite ID. Do not add ALL/ANY choices, minimum counts, custom expressions, pluggable algorithms, or a rules engine.

Validate configuration before making the registration service available. The course identifier must be valid, capacity must be a positive integer, and prerequisite IDs must be parsed and normalized consistently. Missing or malformed required configuration must cause a clear startup failure, with no arbitrary defaults. An explicitly empty prerequisite set is valid when the offering has no prerequisites.

Load the properties once at startup and do not implement live reload. Registration data remains in memory and is not durable across process restarts. The configuration loader produces an immutable configuration value; the registration service receives an offering created from that validated value and does not read the properties file during enrollment operations.

## Repository Facts

- No application starter exists.
- No build or test framework exists.
- No source or test conventions exist.
- IntelliJ metadata references Java/JDK 23, but it does not constitute an implementation.

## Approved Technical Decisions

| ID | Decision | Approved baseline | Status |
|---|---|---|---|
| A-1 | Java compatibility, build, and testing | IntelliJ may use JDK 23; minimum runtime is Java 21; Maven Wrapper, Maven Compiler Plugin with `maven.compiler.release=21` (`--release 21`), and JUnit 5/Jupiter. Pin Maven distribution, plugins, and dependencies to versions compatible with Java 21. Verify the complete build and tests using JDK 21; a JDK 23 build is optional and must retain release 21. | APPROVED |
| A-2 | Application interface | A registration service owns all business logic. A small CLI is a thin demonstration interface for input, service invocation, result display, and enrollment/waitlist status only. No frontend, REST/HTTP server, Spring Boot, authentication, or web infrastructure. | APPROVED |
| A-3 | Operation result representation | Use `RegistrationStatus` enum and a small immutable `OperationResult` carrying status, human-readable message, optional promoted learner ID, and optional missing prerequisite IDs. Business outcomes use statuses `ENROLLED`, `WAITLISTED`, `INELIGIBLE`, `DUPLICATE_ENROLLMENT`, `DUPLICATE_WAITLIST`, `INVALID_REQUEST`, `DROPPED`, `NOT_ENROLLED`, and `OPERATION_FAILED`. Startup configuration and unexpected technical failures use exceptions; do not swallow unexpected failures or treat programming defects as normal outcomes. | APPROVED |
| A-4 | In-process concurrency | Serialize every operation that inspects or mutates registration state across the complete business transition, including drop/promotion. Reads use the same synchronization boundary or a consistent snapshot. Service instances sharing a store share the same lock/boundary. Use focused tests for competing final-seat applications and duplicate drops; do not add distributed coordination. | APPROVED |
| A-5 | Persistence | Use an in-memory store for the single configured offering, active enrollments, ordered waitlist, and minimal learner state. Registration state is volatile and resets on process restart. The external D-7 configuration file remains on disk and contains offering data only; it is loaded and validated before initializing an empty store and service. No database or file-based registration persistence. | APPROVED |

### A-1 — Java compatibility baseline

The existing IntelliJ development JDK is Java 23; this is an environment fact, not the minimum runtime requirement. The application must run on Java 21 or later, and Maven compilation must use `maven.compiler.release=21`, which invokes the compiler's `--release 21` option and constrains language features, standard-library APIs, and bytecode to Java 21. Do not use Java 22/23 APIs or language features, preview features, or APIs unavailable on Java 21.

Use the Maven Wrapper, a pinned Maven Compiler Plugin configured with release 21, JUnit 5/Jupiter, and a pinned Maven test runner. Pin the Maven distribution, plugins, and test/runtime dependencies to versions verified to run with Java 21. Required compatibility verification is a complete compile and test run under JDK 21 plus confirmation of the release-21 compiler setting. An additional JDK 23 build is optional and must preserve release 21. IntelliJ building under JDK 23 alone is not proof of compatibility.

### A-3 — Result behavior

Use normal result values for expected business outcomes; exceptions are reserved for startup configuration failures and genuinely unexpected technical failures. A successful drop may include the promoted learner ID. An ineligible application should include missing prerequisite IDs where practical. Recoverable injected/technical failures that are explicitly rolled back may return `OPERATION_FAILED`; unexpected exceptions must not be silently swallowed or indiscriminately converted to that status. The result model must support TC-26's atomic rollback behavior.

### A-4 — Synchronization boundary

All service operations that inspect or mutate shared enrollment/waitlist state must use one shared synchronization boundary for the complete operation. A synchronized method on a single shared service instance is acceptable only if all callers use it. If multiple service instances share a store, they must share the same lock/boundary. Status reads must use that boundary or return a consistent snapshot and must never expose intermediate state. No distributed locks or complex concurrency infrastructure are in scope.

## Prerequisite Model

The project owner has approved the set-based prerequisite model in D-3. It is intentionally minimal: an offering requires prerequisite IDs, and a learner is eligible when their completed set contains all required IDs.

Eligibility is checked on application and immediately before promotion. An ineligible application is rejected without creating enrollment or waitlist state. A previously rejected learner may apply again after becoming eligible.

## Approved Application and Enrollment Lifecycle

An application is a request, not a durable enrollment. No rejected-application history is required by the owner decisions or the available source requirements summary. The minimal approach treats applications as service requests and does not add a history store.

- A learner may apply multiple times over time.
- An ineligible application is rejected and creates neither enrollment nor waitlist registration.
- Rejection does not block a fresh application after the learner completes prerequisites.
- Existing active enrollment prevents another active enrollment; existing waitlist registration prevents a duplicate queue entry.
- A voluntary drop ends the active enrollment. A later fresh application is processed as a new request and receives no prior seat or queue priority.

## Approved Waitlist and Promotion Policy

Only eligible learners are admitted to the waitlist. Each learner can have at most one waitlist entry and cannot be both enrolled and waitlisted.

The waitlist is FIFO. Immediately before promotion, recheck the selected learner's current eligibility. If found ineligible, cancel and remove that waitlist registration, then continue scanning from the next queue position. Do not retain the old position. If the learner becomes eligible later, they must submit a new application and receive a new queue position.

## Approved Request and Vacancy Processing

For a new application, perform these checks in order:

1. Validate the request and learner identity.
2. Reject a learner with an active enrollment or existing waitlist registration.
3. Check all required prerequisites.
4. On any failure, return the appropriate outcome without mutating state or triggering unrelated promotion.
5. For a valid eligible applicant, process available seats and existing waiters in FIFO order. Promote existing eligible waitlisted learners before allocating a seat to the new applicant. Remove and skip any entries found ineligible during this scan.
6. If an eligible existing waiter is promoted and no seat remains for the applicant, append the applicant to the queue tail once.
7. If no eligible waiter can use the vacancy, allow the new eligible applicant to take it (approved Option A).

Option A is approved by the project owner. The former Option B, which reserved vacant capacity while waitlist entries remained, is not applicable.

On a successful drop, process the newly available seat atomically: remove the learner's active enrollment, cancel/remove ineligible waitlist entries encountered, and promote the earliest eligible waiter if present. If no eligible waiter remains, leave the seat available for a later eligible applicant. Do not restore the dropping learner's former seat or waitlist position.

Eligibility is checked at application and immediately before promotion. There is no background promotion scheduler. A learner removed for ineligibility must apply again after becoming eligible.

## Approval Status

Decisions D-1 through D-7 and A-1 through A-5 remain approved project-owner decisions. The separate implementation authorization gate described during planning was satisfied when the project owner authorized implementation on 2026-12-10. The approved implementation is complete and has undergone final review; the recorded acceptance suite reports 27 passing tests with zero failures or errors. The test record is documented in AI Entry 7 and does not claim independent reproduction by every reviewer. The project is proceeding toward its feature-branch pull request and review.

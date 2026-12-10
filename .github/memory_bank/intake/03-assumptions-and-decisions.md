# 03 - Assumptions and Decisions

## Confirmed Source Requirements

The assessment brief supplied for this project states the following source requirements:

- Support enrollment, dropping, and FIFO waitlist promotion for one course offering.
- A learner may enroll only once.
- When full, eligible learners join the waitlist; when a seat opens, promote the earliest eligible learner.
- Use the supplied starter's data model. If there is no starter, a small service or command-line prototype with an in-memory store is sufficient.
- State prerequisite and waitlist assumptions, and explicitly define whether an ineligible learner is skipped or remains waiting; apply the selected policy consistently.
- The source contains exactly AC-1 through AC-7. Their exact scope is reproduced in `01-requirements-analysis.md`; project-owner decisions are not additional source acceptance criteria.
- The assessment excludes a frontend, catalog, payments, identity integrations, multi-term registration, deployment, and a new database unless required by the starter. It does not ask for separate implementation scenarios or a configurable policy engine.

The original phrase is "A learner may enroll only once." It does not clarify whether this restriction applies for the learner's lifetime in the offering or only while an enrollment is active. The lifetime interpretation was possible; D-2 records the project owner's selected active-enrollment interpretation.

The source brief was present in the repository root during initial discovery. At a later review it was unavailable at its previously recorded repository path. That is a repository-location observation only; the assessment brief was supplied separately and this record uses its requirements. Implementation has since been completed.

## Approved Project-Owner Decisions

| ID | Decision | Approved Rule |
|---|---|---|
| D-1 | Application versus enrollment | An application is a learner's request to join; enrollment is allocation of a seat. A request may be rejected or waitlisted without becoming an enrollment. A learner may apply multiple times over time. An ineligible rejection creates no enrollment or waitlist entry and does not prevent a later fresh application. |
| D-2 | Active enrollment limit | Project-owner interpretation of "a learner may enroll only once": at most one active enrollment at a time. A voluntary drop terminates that active enrollment; the learner may submit a fresh eligible application, with no previous enrollment or waitlist priority. The lifetime-wide interpretation was also possible from the source wording. The implemented model tracks current enrollment and waitlist state rather than a permanent lifetime enrollment history. |
| D-3 | Prerequisite model | Project-owner assumption: represent offering requirements and learner completions as sets of prerequisite IDs; require every offering-required ID to be in the learner's completed set. As an implementation decision, check eligibility on application and immediately before promotion using current learner prerequisite data. The source requires prerequisite-based eligibility but does not define representation or ALL/ANY semantics. |
| D-4 | Waitlist admission and promotion safeguard | The source requires the candidate to choose skip versus retain for an ineligible waiter. Project-owner interpretation: only eligible learners may join the waitlist; if an existing waiter is found ineligible before promotion, permanently cancel/remove that queue registration and continue FIFO. Later eligibility requires a fresh application and new queue position. |
| D-5 | Existing-waiter priority | Project-owner extension of source FIFO promotion: existing eligible waitlisted learners have priority over new applicants when available capacity is processed. Validate a new application before promotion side effects; promote the earliest eligible waiter first, then evaluate the new applicant against remaining capacity. |
| D-6 | Vacant seat with no eligible waiter | Project-owner policy resolving an unspecified vacancy scenario: select Option A, allowing a new eligible applicant to take the vacant seat if no eligible waiter can be promoted. This is consistent with the source's available-capacity enrollment criterion, but Option A is not a named source requirement. Option B is not applicable. |
| D-7 | Externalized course configuration | Project-owner engineering decision: maintain offering identity, capacity, and prerequisite IDs in an external Java `.properties` file, load and validate at startup, and require restart for changes. The source permits a small prototype but does not require externalized configuration. The eligibility semantics remain the D-3 assumption. |

### Source Ambiguities and Project-Owner Interpretations

The assessment requires prerequisite-based eligibility and requires the candidate to state assumptions; it does not define prerequisite representation, ALL versus ANY semantics, grades/course records, or how completion information is obtained. Under D-3, the owner selected prerequisite-ID sets and ALL-required-ID semantics as the minimal prototype model. This is an assumption, not a source-defined algorithm.

The source requires a consistent choice between skipping and retaining an ineligible waiter. Under D-4, the owner interprets skipping as permanent cancellation/removal from the queue, with later eligibility requiring a fresh application and a new position. The assessment does not explicitly require permanent cancellation or loss of queue position.

The source requires FIFO promotion of the earliest eligible learner. Under D-5, the owner extends that ordering to prioritize existing eligible waiters over new applicants; that new-applicant ordering is not explicit in the source.

The source's available-capacity enrollment criterion is compatible with D-6 Option A, but the assessment does not name Option A or define the precise vacant-seat interaction with ineligible waitlist entries. D-6 records the owner's selected policy.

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
| A-1 | Java compatibility, build, and testing | Project-owner technical choice, not a source-specified Java/build requirement: IntelliJ may use JDK 23; minimum runtime is Java 21; use Maven Wrapper, Maven Compiler Plugin with `maven.compiler.release=21` (`--release 21`), and JUnit 5/Jupiter. Pin compatible versions and verify on JDK 21. | APPROVED |
| A-2 | Application interface | Project-owner selection of the source-permitted no-starter fallback: a registration service owns business logic and a thin CLI handles input/results/status. No frontend, REST/HTTP server, Spring Boot, authentication, or web infrastructure. This is not a separately numbered acceptance criterion. | APPROVED |
| A-3 | Operation result representation | Project-owner design choice, not a source-prescribed API/data format: use `RegistrationStatus` and an immutable `OperationResult` with message and optional promotion/missing-prerequisite details. Expected business outcomes use the approved statuses; startup and unexpected technical failures use exceptions. | APPROVED |
| A-4 | In-process concurrency | Supplementary project-owner robustness decision. AC-6 conditions preservation/testing of concurrency on a starter that uses concurrent requests. Initial discovery found no starter, transaction, or concurrency pattern; the owner nevertheless selected complete-operation shared in-process synchronization and focused final-seat/duplicate-drop tests. No distributed coordination. | APPROVED |
| A-5 | Persistence | Project-owner implementation choice using the source-permitted in-memory prototype fallback: one in-memory store, with volatile registration state reset on restart. The source does not prescribe this exact store design or lifecycle. External offering configuration is D-7. | APPROVED |

### A-1 — Java compatibility baseline

The existing IntelliJ development JDK is Java 23; this is an environment fact, not the minimum runtime requirement. The application must run on Java 21 or later, and Maven compilation must use `maven.compiler.release=21`, which invokes the compiler's `--release 21` option and constrains language features, standard-library APIs, and bytecode to Java 21. Do not use Java 22/23 APIs or language features, preview features, or APIs unavailable on Java 21.

Use the Maven Wrapper, a pinned Maven Compiler Plugin configured with release 21, JUnit 5/Jupiter, and a pinned Maven test runner. Pin the Maven distribution, plugins, and test/runtime dependencies to versions verified to run with Java 21. Required compatibility verification is a complete compile and test run under JDK 21 plus confirmation of the release-21 compiler setting. An additional JDK 23 build is optional and must preserve release 21. IntelliJ building under JDK 23 alone is not proof of compatibility.

### A-3 — Result behavior

Use normal result values for expected business outcomes; exceptions are reserved for startup configuration failures and genuinely unexpected technical failures. A successful drop may include the promoted learner ID. An ineligible application should include missing prerequisite IDs where practical. Recoverable injected/technical failures that are explicitly rolled back may return `OPERATION_FAILED`; unexpected exceptions must not be silently swallowed or indiscriminately converted to that status. The result model must support TC-26's atomic rollback behavior.

### A-4 — Synchronization boundary

All service operations that inspect or mutate shared enrollment/waitlist state must use one shared synchronization boundary for the complete operation. A synchronized method on a single shared service instance is acceptable only if all callers use it. If multiple service instances share a store, they must share the same lock/boundary. Status reads must use that boundary or return a consistent snapshot and must never expose intermediate state. No distributed locks or complex concurrency infrastructure are in scope.

## Prerequisite Model

The source requires prerequisite-based eligibility but does not define its data model or all/any semantics. The project owner selected D-3's set-based ALL-prerequisites model as an explicit assumption: an offering requires prerequisite IDs, and a learner is eligible when their completed set contains all required IDs.

As an implementation decision, eligibility is checked on application and immediately before promotion using the learner's current prerequisite data. Completion data is prototype input; there is no integration with an authoritative academic record system. An ineligible application is rejected without creating enrollment or waitlist state. A previously rejected learner may apply again after becoming eligible.

## Approved Application and Enrollment Lifecycle

An application is a request, not a durable enrollment. No rejected-application history is required by the owner decisions or the available source requirements summary. The minimal approach treats applications as service requests and does not add a history store.

- A learner may apply multiple times over time.
- An ineligible application is rejected and creates neither enrollment nor waitlist registration.
- Rejection does not block a fresh application after the learner completes prerequisites.
- Existing active enrollment prevents another active enrollment; existing waitlist registration prevents a duplicate queue entry.
- A voluntary drop ends the active enrollment. A later fresh application is processed as a new request and receives no prior seat or queue priority.

## Approved Waitlist and Promotion Policy

The source requires a consistent skip-or-retain policy for ineligible waiters. Under the project owner's D-4 interpretation, only eligible learners are admitted to the waitlist, and a waiter later found ineligible is permanently removed when skipped. Each learner can have at most one waitlist entry and cannot be both enrolled and waitlisted.

The source requires FIFO promotion of the earliest eligible learner and requires the candidate to define skip versus retain behavior. Under D-4, immediately before promotion recheck the selected learner's current eligibility; if ineligible, permanently remove that registration and continue scanning. Do not retain the old position. If the learner becomes eligible later, they must submit a new application and receive a new queue position. Permanent removal and lost position are the owner's selected interpretation, not explicit source details.

## Approved Request and Vacancy Processing

The source requires safe handling of invalid requests and duplicate drops without corrupting registration state. The owner selected the stronger request-isolation safeguard that invalid, duplicate, and ineligible applications do not cause unrelated queue pruning or promotion; this additional rule is verified by TC-25.

For a new application, perform these checks in order:

1. Validate the request and learner identity.
2. Reject a learner with an active enrollment or existing waitlist registration.
3. Check all required prerequisites.
4. On any failure, return the appropriate outcome without mutating state or triggering unrelated promotion.
5. For a valid eligible applicant, process available seats and existing waiters in FIFO order. Promote existing eligible waitlisted learners before allocating a seat to the new applicant. Remove and skip any entries found ineligible during this scan.
6. If an eligible existing waiter is promoted and no seat remains for the applicant, append the applicant to the queue tail once.
7. If no eligible waiter can use the vacancy, allow the new eligible applicant to take it (approved Option A).

Option A is the project-owner's approved resolution of the unspecified vacancy scenario. It is consistent with source AC-1's available-capacity enrollment criterion, but the assessment does not name Option A or prescribe this exact interaction. The former Option B, which reserved vacant capacity while waitlist entries remained, is not applicable.

AC-5 requires invalid requests and duplicate drops to return clear results without corrupting enrollment, capacity, or waitlist state. The project owner selected the stronger request-isolation rule that invalid, duplicate, and ineligible application requests do not cause unrelated promotions, queue pruning, or other state changes; TC-25 verifies this additional safeguard.

On a successful drop, process the newly available seat atomically: remove the learner's active enrollment, cancel/remove ineligible waitlist entries encountered, and promote the earliest eligible waiter if present. If no eligible waiter remains, leave the seat available for a later eligible applicant. Do not restore the dropping learner's former seat or waitlist position.

Eligibility is checked at application and immediately before promotion. There is no background promotion scheduler. A learner removed for ineligibility must apply again after becoming eligible.

## Approval Status

Decisions D-1 through D-7 and A-1 through A-5 remain approved project-owner decisions. The separate implementation authorization gate described during planning was satisfied when the project owner authorized implementation on 2026-12-10. The approved implementation is complete and has undergone final review; the recorded acceptance suite reports 27 passing tests with zero failures or errors. The test record is documented in AI Entry 7 and does not claim independent reproduction by every reviewer. The project is proceeding toward its feature-branch pull request and review.

# CourseFlow Design

## Architecture

`Main` loads the external course properties, creates the immutable `CourseConfiguration`, converts it to an `Offering`, and constructs one `InMemoryRegistrationStore` and `RegistrationService`. `CourseFlowCli` is a thin input/output adapter; it calls the service for applications, drops, and status and does not decide eligibility, capacity, duplicates, or promotion.

`RegistrationService` owns request validation and all registration rules. `InMemoryRegistrationStore` owns the current state reference, offering, and one shared lock. Multiple service instances using the same store therefore use the same synchronization boundary. The domain records represent an offering, learner prerequisite data, enrollment, and ordered waitlist entry.

## Source Requirements, Assumptions, and Owner Decisions

The assessment source defines the bounded one-offering workflow and exactly AC-1 through AC-7. It requires prerequisite-based eligibility, FIFO promotion of the earliest eligible waiter, and a consistent choice to skip or retain an ineligible waiter. It does not specify whether "a learner may enroll only once" is lifetime-wide or active-only, prerequisite representation/ALL-versus-ANY semantics, consequences of skipping, priority between waiters and new applicants, or the exact vacant-seat policy.

The project owner selected the following interpretations and additional decisions; they are not extra source requirements:

- D-2 interprets "only once" as at most one active enrollment. A voluntary drop ends it; the learner may make a fresh eligible application with no previous enrollment or waitlist priority. A lifetime restriction was also possible. The implementation tracks current state rather than permanent enrollment history.
- D-3 represents offering requirements and learner completions as prerequisite-ID sets and requires all offering IDs. Completion data is prototype input; no authoritative academic-record system is integrated. Eligibility is checked on application and immediately before promotion.
- D-4 interprets skipping an ineligible waiter as permanently removing that registration. Later eligibility requires a fresh application and new queue position.
- D-5 extends FIFO to give existing eligible waiters priority over new applicants.
- D-6 selects Option A: if no eligible waiter can use the seat, a new eligible applicant may take it. This is consistent with available-capacity enrollment but is not a separately specified source policy.
- AC-5 requires invalid requests and duplicate drops to be clear and non-corrupting. The owner additionally chose that invalid, duplicate, or ineligible application requests cause no unrelated promotion, pruning, or state changes.
- AC-6's concurrency instruction is conditional on a supplied starter using concurrent requests. Initial discovery found no starter or concurrency pattern; A-4 nevertheless selects in-process operation-level synchronization as an additional safeguard. TC-17 through TC-19 verify this supplementary choice.

The source-to-decision distinction and complete decision register are maintained in `.github/memory_bank/intake/01-requirements-analysis.md` and `.github/memory_bank/intake/03-assumptions-and-decisions.md`.

## Configuration

`CourseConfigurationLoader` reads `config/courseflow.properties` once at startup. It requires a valid `course.id`, positive integer `course.capacity`, and present `course.required-prerequisites`. A present but empty prerequisite value is valid. Comma-separated IDs are trimmed, validated, and kept in an immutable set. Missing or invalid settings throw `ConfigurationException`; the service does not read files during registration operations. Configuration changes require restart.

## Enrollment and eligibility

The source requires enrollment of eligible learners when capacity remains and eligible waitlisting when full (AC-1/AC-2). Under D-2, an application after a voluntary drop is allowed as a new request. An application validates learner ID and prerequisite input, then checks active enrollment and waitlist duplicates before eligibility. AC-5 requires safe, non-corrupting invalid operations; the stronger rule that an ineligible, duplicate, or invalid request causes no unrelated promotion or queue cleanup is an owner-selected isolation safeguard. D-3's eligibility assumption requires the learner's completed set to contain every configured offering prerequisite.

The source requires FIFO promotion of the earliest eligible waiter when a seat opens (AC-3/AC-4). D-5 extends that rule to prioritize existing eligible waiters over a new applicant when available capacity is processed. Under D-4, ineligible waiters encountered during a scan are permanently removed and scanning continues; this is the selected interpretation of skip, not an explicit source requirement. D-6 Option A allows a new eligible applicant to use the vacancy if no eligible waiter remains; it resolves an unspecified scenario and is consistent with available-capacity enrollment. Otherwise, the new applicant is appended once to the queue tail.

## Drop and promotion

The source requires dropping an enrolled learner and promoting the earliest eligible waiter according to the documented policy (AC-3/AC-4). Under the selected policy, a drop opens a seat, scans waiters from the head, rechecks each learner's stored prerequisite data, removes newly ineligible waiters, and promotes the earliest eligible learner. If no eligible waiter remains, the seat stays vacant. A removed learner must make a fresh application to regain a queue position; permanent removal is D-4.

The package-private `refreshWaitlistedLearner` method represents updated completion data before promotion eligibility is rechecked; profile management is not exposed as a CLI command.

## Atomic state transitions and synchronization

The project owner selected A-4's shared in-process synchronization even though source AC-6 only conditionally asks to preserve/test concurrency if the supplied starter uses concurrent requests, and discovery found no such starter pattern. All applications, drops, learner eligibility refreshes, and snapshots use the store's shared lock. The lock serializes complete operations and prevents concurrent callers from observing intermediate state. Status reads return immutable snapshots taken under the same lock.

Synchronization alone does not provide rollback: it prevents another thread from interleaving, but it does not undo mutations already made if an operation fails. CourseFlow therefore copies the current `RegistrationState` while holding the lock and performs all removals, promotions, and queue changes only against that staged copy. It validates capacity, uniqueness, FIFO sequence, profiles, and enrollment eligibility before publishing the new state with one store-reference replacement. If a recoverable failure occurs before publication, the staged copy is discarded and the original state remains intact. Unexpected technical exceptions are not converted into ordinary operation results.

TC-26 injects a package-private recoverable exception after an eligible waiter has been removed from the staged queue and selected for promotion but before commit. The assertion compares the complete pre- and post-operation snapshots: the dropping learner remains enrolled, the full waitlist remains unchanged, and the result is `OPERATION_FAILED`.

## Results

`OperationResult` is an immutable value containing the exact `RegistrationStatus`, a human-readable message, an optional promoted learner ID, and optional missing prerequisite IDs. Expected business outcomes are values, not exceptions. Configuration errors and unexpected programming/technical failures remain exceptions.

## Persistence and trade-offs

Registration state is process-local and volatile; restart creates an empty store. Only course configuration persists in the external properties file. The design supports one offering in one process, with simple in-memory collections and synchronization rather than a database, web stack, or distributed coordination.

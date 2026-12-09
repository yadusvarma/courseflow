# CourseFlow Design

## Architecture

`Main` loads the external course properties, creates the immutable `CourseConfiguration`, converts it to an `Offering`, and constructs one `InMemoryRegistrationStore` and `RegistrationService`. `CourseFlowCli` is a thin input/output adapter; it calls the service for applications, drops, and status and does not decide eligibility, capacity, duplicates, or promotion.

`RegistrationService` owns request validation and all registration rules. `InMemoryRegistrationStore` owns the current state reference, offering, and one shared lock. Multiple service instances using the same store therefore use the same synchronization boundary. The domain records represent an offering, learner prerequisite data, enrollment, and ordered waitlist entry.

## Configuration

`CourseConfigurationLoader` reads `config/courseflow.properties` once at startup. It requires a valid `course.id`, positive integer `course.capacity`, and present `course.required-prerequisites`. A present but empty prerequisite value is valid. Comma-separated IDs are trimmed, validated, and kept in an immutable set. Missing or invalid settings throw `ConfigurationException`; the service does not read files during registration operations. Configuration changes require restart.

## Enrollment and eligibility

An application validates the learner ID and prerequisite input, then checks active enrollment and waitlist duplicates before eligibility. An ineligible, duplicate, or invalid request returns its explicit `RegistrationStatus` without mutating state or triggering unrelated promotions. Eligibility requires the learner's completed prerequisite set to contain every configured offering prerequisite.

An eligible application reconciles any available capacity against existing waiters in FIFO order before allocating a seat to the new applicant. Ineligible waiters encountered during a promotion scan are removed; the scan continues. If no eligible waiter remains, an eligible applicant may use the vacancy (approved Option A). Otherwise, the new applicant is appended once to the queue tail.

## Drop and promotion

A drop request must identify an active enrollment. It opens a seat, scans waiters from the head, rechecks each learner's stored prerequisite data, removes newly ineligible waiters, and promotes the earliest eligible learner. If no eligible waiter remains, the seat stays vacant. A removed learner must make a fresh application to regain a queue position.

The package-private `refreshWaitlistedLearner` method represents updated completion data before promotion eligibility is rechecked; profile management is not exposed as a CLI command.

## Atomic state transitions and synchronization

All applications, drops, learner eligibility refreshes, and snapshots use the store's shared lock. The lock serializes complete operations and prevents concurrent callers from observing intermediate state. Status reads return immutable snapshots taken under the same lock.

Synchronization alone does not provide rollback: it prevents another thread from interleaving, but it does not undo mutations already made if an operation fails. CourseFlow therefore copies the current `RegistrationState` while holding the lock and performs all removals, promotions, and queue changes only against that staged copy. It validates capacity, uniqueness, FIFO sequence, profiles, and enrollment eligibility before publishing the new state with one store-reference replacement. If a recoverable failure occurs before publication, the staged copy is discarded and the original state remains intact. Unexpected technical exceptions are not converted into ordinary operation results.

TC-26 injects a package-private recoverable exception after an eligible waiter has been removed from the staged queue and selected for promotion but before commit. The assertion compares the complete pre- and post-operation snapshots: the dropping learner remains enrolled, the full waitlist remains unchanged, and the result is `OPERATION_FAILED`.

## Results

`OperationResult` is an immutable value containing the exact `RegistrationStatus`, a human-readable message, an optional promoted learner ID, and optional missing prerequisite IDs. Expected business outcomes are values, not exceptions. Configuration errors and unexpected programming/technical failures remain exceptions.

## Persistence and trade-offs

Registration state is process-local and volatile; restart creates an empty store. Only course configuration persists in the external properties file. The design supports one offering in one process, with simple in-memory collections and synchronization rather than a database, web stack, or distributed coordination.

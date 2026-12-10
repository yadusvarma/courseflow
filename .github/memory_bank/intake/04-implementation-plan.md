# 04 - Implementation Plan

## Implementation Baseline

No application starter existed at the planning stage. The approved baseline was a proportionate Java 21-compatible service with a thin CLI, Maven Wrapper, JUnit 5, external startup configuration, and an in-memory registration store. The project owner granted the separate implementation authorization on 2026-12-10; the approved implementation is complete and has undergone final review. The recorded acceptance suite reports 27 passing tests with zero failures or errors. The project is proceeding toward its feature-branch pull request and review. The implementation sequence and rationale below are retained as the plan against which the work was completed.

The source assessment defines exactly AC-1 through AC-7. The service/CLI, Java/Maven/JUnit baseline, external configuration, detailed enrollment lifecycle, active-only interpretation, ALL-prerequisite model, ineligible-waiter cancellation, new-applicant priority, vacant-seat Option A, strict request isolation, and unconditional in-process synchronization are project-owner assumptions or engineering decisions. These classifications are explicit below and in the decision register; they do not add source acceptance criteria.

## Proposed Architecture

The source permits a small service or CLI prototype with an in-memory store if there is no starter. The project owner selected this architecture:

- A startup configuration loader for the one offering. It reads a Java properties file, validates course-specific data, and returns an immutable configuration before the offering or registration service is created.
- A domain model for the offering, learner, prerequisite sets, active enrollment, and waitlist entries. An application is a request/operation and is not equivalent to an enrollment; rejected application history need not be persisted.
- A registration service responsible for validation and atomic state transitions.
- An in-memory store for one offering.
- A thin CLI entry point that accepts input, invokes the service, and displays results and current enrollment/waitlist status; it contains no business rules.
- Focused unit tests for state transitions and integration tests for the CLI or complete service workflow.

Use Java 21 as the minimum runtime and Maven compiler release target. Use Maven Wrapper and JUnit 5/Jupiter with pinned Java-21-compatible Maven distribution, plugins, and dependencies. Avoid HTTP infrastructure, frameworks, separate repositories, authentication, database setup, live configuration reload, and a general-purpose policy engine.

## Startup and Configuration

Startup must complete these steps before registration operations are available:

1. Locate `config/courseflow.properties`.
2. Load its Java properties.
3. Parse and validate the course offering identifier, positive integer capacity, and required prerequisite IDs.
4. Create the offering from the validated configuration.
5. Initialize the in-memory registration store with that offering.
6. Construct and expose the registration service with the initialized store.

The minimum properties contract is:

```properties
course.id=COURSE-101
course.capacity=3
course.required-prerequisites=JAVA-101,SQL-101
```

Missing files or required properties, a missing/blank course identifier, non-positive or malformed capacity, or malformed prerequisite entries produce a clear startup failure. Do not fall back to arbitrary defaults or expose a registration service with an invalid offering. The prerequisite property must be present; an explicitly empty value represents an offering with no prerequisites and is valid. Normalize IDs consistently by trimming surrounding whitespace; reject blank IDs within a non-empty list.

Load configuration once per process and treat it as immutable for that process. There is no live reload; edits take effect after restart. The configuration contains offering data only. Eligibility remains fixed: all required IDs must be present in the learner's completed set. The loader does not own enrollment, waitlist, or eligibility business logic. The registration service receives an already validated offering and never reads the properties file during an enrollment operation. In-memory registrations remain non-durable across restarts.

## Component Responsibilities

| Component | Responsibility | Existing Reuse | Proposed File |
|---|---|---|---|
| CourseConfigurationLoader | Locate, load, parse, and validate the external Java properties; produce a valid immutable configuration or fail startup clearly. No enrollment or waitlist logic. | None. | `src/main/java/.../CourseConfigurationLoader.java` |
| CourseConfiguration | Immutable value containing the validated offering identifier, capacity, and required prerequisite IDs. | None. | `src/main/java/.../CourseConfiguration.java` |
| Offering | Holds capacity and required prerequisite IDs. | None. | `src/main/java/.../Offering.java` |
| Learner | Holds stable identity and completed prerequisite IDs. | None. | `src/main/java/.../Learner.java` |
| Active enrollment | Represents allocation of one seat; at most one active enrollment per learner. | None. | `src/main/java/.../Enrollment.java` or a minimal enrollment record |
| WaitlistEntry | Represents one eligible learner's current FIFO position. An ineligible entry is canceled and removed when discovered during promotion. | None. | `src/main/java/.../WaitlistEntry.java` |
| RegistrationService | Accepts application requests, checks eligibility/duplicates, prioritizes existing waiters, and coordinates atomic enroll/drop/promotion transitions. | None. | `src/main/java/.../RegistrationService.java` |
| InMemoryRegistrationStore | Stores the one offering, learner state, enrollment set, and ordered waitlist. | None. | `src/main/java/.../InMemoryRegistrationStore.java` |
| RegistrationStatus | Enum for `ENROLLED`, `WAITLISTED`, `INELIGIBLE`, `DUPLICATE_ENROLLMENT`, `DUPLICATE_WAITLIST`, `INVALID_REQUEST`, `DROPPED`, `NOT_ENROLLED`, and `OPERATION_FAILED`. | None. | `src/main/java/.../RegistrationStatus.java` |
| OperationResult | Small immutable result containing status, human-readable message, optional promoted learner ID, and optional missing prerequisite IDs. | None. | `src/main/java/.../OperationResult.java` |
| CLI | Accepts input, calls RegistrationService, and displays results/current status. It does not own business rules. | No existing CLI. | `src/main/java/.../Main.java` |
| Unit tests | Verify service invariants and operation outcomes. | No framework currently exists. | `src/test/java/.../*Test.java` |
| Integration tests | Exercise CLI/service workflows end to end. | No convention exists. | `src/test/java/.../*IntegrationTest.java` |

The package root is illustrative and should be kept short and conventional once implementation is approved.

`Main` (or the approved entry point) coordinates startup in this order: loader → validated configuration → offering → in-memory store → registration service. The service receives the offering/store dependencies and does not perform configuration I/O.

The CLI only parses interaction, invokes the service, and formats returned results and status. Expected business outcomes use `OperationResult`; startup configuration failures and genuinely unexpected technical failures use exceptions. Do not silently swallow unexpected exceptions or convert programming defects into `OPERATION_FAILED`. A recoverable operation failure may return that status only when the operation is rolled back.

## Existing Component Reuse

There are no existing source components to reuse. The project should not introduce abstractions without a direct role in the bounded workflow.

## Enrollment Workflow

```mermaid
flowchart TD
    A[Application request] --> B{Request and learner identity valid?}
    B -- No --> X[INVALID_REQUEST]
    B -- Yes --> C{Already actively enrolled?}
    C -- Yes --> D[Reject duplicate active enrollment; no mutation]
    C -- No --> E{Already waitlisted?}
    E -- Yes --> F[Reject duplicate waitlist registration; no mutation]
    E -- No --> G{All prerequisites completed?}
    G -- No --> H[Reject application; no enrollment or waitlist entry]
    G -- Yes --> I{Capacity available?}
    I -- No --> J[Append applicant once to waitlist tail]
    I -- Yes --> K{Existing waitlist entries remain?}
    K -- No --> L[Allocate available seat to applicant]
    K -- Yes --> M[Examine next waiter in FIFO order]
    M --> N{Waiter currently eligible?}
    N -- No --> O[Cancel and remove ineligible waiter]
    O --> K
    N -- Yes --> P[Promote earliest eligible waiter]
    P --> Q{Capacity still available?}
    Q -- Yes --> K
    Q -- No --> J
```

The source requires a clear, non-corrupting response to invalid requests and duplicate drops (AC-5). The approved validation sequence is request/identity validation, active-enrollment duplicate check, waitlist duplicate check, prerequisite validation, then capacity/waitlist processing. The stronger rule that invalid, duplicate, and ineligible requests cause no mutation and do not trigger unrelated promotion is an owner-selected request-isolation safeguard, covered by TC-25.

The source requires FIFO promotion of the earliest eligible waiter; it does not define existing-waiter priority over a new applicant. D-5 extends FIFO to prioritize existing eligible waiters. If a valid applicant arrives while capacity is available, repeatedly scan the existing queue in FIFO order while seats and waitlist entries remain. Under D-4, cancel/remove entries found ineligible and continue scanning; permanent removal and loss of position are the owner's interpretation of "skip." Only when no eligible waiter remains or no capacity remains is the new applicant enrolled into any remaining seat or appended to the queue tail if full. D-6 Option A lets a new eligible applicant take the vacancy when no eligible waiter remains. This resolves an unspecified scenario and is consistent with the source's available-capacity criterion, but is not a named source policy. D-1 permits a fresh application after rejection. D-2 interprets "a learner may enroll only once" as at most one active enrollment: voluntary drop ends it, and later application is fresh with no previous priority; a lifetime restriction was also possible.

Waitlist reconciliation, promotion, and the new applicant's resulting enrollment/waitlist outcome form one atomic state transition. A failure must leave the pre-operation state unchanged.

## Drop and Promotion Workflow

```mermaid
flowchart TD
    A[Drop request] --> B{Learner actively enrolled?}
    B -- No --> C[NOT_ENROLLED or INVALID_REQUEST]
    B -- Yes --> D[Remove learner from enrolled]
    D --> E[Open one seat]
    E --> F{Waitlist entries remain?}
    F -- No --> K[Leave seat vacant]
    F -- Yes --> G[Examine next entry in FIFO order]
    G --> H{Current candidate eligible?}
    H -- No --> I[Cancel and remove candidate]
    I --> F
    H -- Yes --> J[Remove candidate from waitlist]
    J --> L[Add candidate to active enrollment]
    L --> M[Commit drop/promotion atomically]
    K --> M
```

The source requires a drop to open a seat and promote the earliest eligible waiter according to the documented policy (AC-3/AC-4). The scan removes any ineligible entries encountered and promotes the first eligible entry in FIFO order. Permanent cancellation and new-applicant/vacancy ordering are D-4 through D-6 project-owner policy choices, not detailed source rules. If no eligible entry remains, the seat stays vacant for a later eligible applicant under D-6.

The drop and promotion sequence must be one atomic state transition:

1. Confirm the learner has an active enrollment.
2. Remove that active enrollment.
3. Examine the waitlist in FIFO order, rechecking eligibility immediately before promotion.
4. Cancel/remove each ineligible entry encountered and continue scanning.
5. Promote the earliest eligible learner, if any; otherwise leave capacity vacant for a new eligible applicant.
6. Commit the drop, cancellations, and promotion together.

If a partial failure occurs while locating or moving a waitlist entry, no learner removal or waitlist mutation is committed.
A later application by the learner who dropped is a new request; it receives no restored seat or waitlist position.

## Waitlist Data Structure

Use an ordered structure with FIFO insertion order. The source requires promotion of the earliest eligible learner and asks the candidate to choose skip or retain. Under D-4, the project owner chose permanent removal of an ineligible waiter, with later eligibility requiring a fresh application and a new position. An approved promotion check:

1. Iterates entries from front to back.
2. Recomputes learner eligibility.
3. Cancels and removes an entry found ineligible, then continues scanning.
4. Removes and promotes the earliest eligible entry.
5. If a valid new applicant is being processed, continues filling available seats from the existing queue before allocating a remaining seat to the applicant.
6. If an ineligible learner later becomes eligible after cancellation, requires a fresh application at the queue tail.

No ineligible learner retains a prior queue position under the D-4 owner interpretation. If the queue contains no eligible learner, D-6 Option A allows a new eligible applicant to use vacant capacity; that precise vacancy policy is an owner decision.

## Capacity and Concurrency Strategy

All state transitions must occur inside one service/store operation:

- Capacity read and enrollment update.
- Waitlist insertion and duplicate check.
- Drop and promotion.
- Waitlist pruning, promotion, and new-applicant outcome for a valid eligible request; validation must precede any promotion side effect.

The source AC-6 concurrency instruction is conditional: preserve an existing transaction/locking pattern and add a focused test where practical if the starter uses concurrent requests. Initial discovery found no starter, transaction, or concurrency mechanism. The project owner nevertheless selected A-4's shared in-process synchronization as an additional engineering safeguard. Use one shared synchronization boundary for every operation that inspects or mutates registration state. The boundary must cover each complete operation and prevent:

- Duplicate enrollment.
- Duplicate waitlist entries.
- Enrollment beyond capacity.
- Lost drop/promotion updates.

Use one shared synchronization boundary for every operation that inspects or mutates registration state, including complete apply, drop/promotion, reconciliation, and status snapshot reads. A synchronized method on one shared `RegistrationService` is acceptable only when all callers use that instance. If multiple service instances share a store, they must use the same lock/boundary; instance-level synchronization on separate instances is insufficient. Reads use the same boundary or return a consistent snapshot so no partial transition is visible. TC-17 through TC-19 verify this owner-selected behavior; they are supplementary engineering tests, not unconditional source acceptance criteria.

Do not introduce distributed locking, database transactions, message brokers, complex concurrent collections, multi-process coordination, or unnecessary executors.

## Persistence Strategy

The source permits an in-memory store for the no-starter fallback. The project owner selected a store for the single offering, active enrollments, ordered waitlist, and minimal learner state. Registration state is process-local and volatile; active enrollments and waitlist registrations are lost on shutdown and are not restored on restart. At startup, load and validate the persistent external offering configuration (D-7), construct the offering, initialize an empty store, then initialize the service.

The external configuration file stores only course identifier, capacity, and required prerequisite IDs; it never stores registration state. Do not introduce PostgreSQL, MySQL, H2, SQLite, file-based registration persistence, migrations, an ORM, or repository frameworks.

## Proposed Build and Test Setup

The Java 21/Maven Wrapper/JUnit 5 baseline is project-owner choice A-1, not a source-prescribed technology. Configure Maven compilation with `maven.compiler.release=21` so the compiler uses `--release 21`, enforcing Java 21 language features, standard-library APIs, and bytecode even when using JDK 23. Do not independently set source and target or use Java 22/23 APIs or preview features. Use JUnit 5/Jupiter and a pinned Maven test runner. Pin Maven distribution, compiler/test plugins, and dependencies to versions verified to run on Java 21.

Required implementation verification: run the complete compile and test suite using JDK 21, verify the release-21 setting, and record actual commands/results. A supplementary JDK 23 build is optional and must retain release 21. A JDK 23-only IntelliJ build is insufficient compatibility evidence. At the planning stage, no build files, wrappers, dependencies, or application code had yet been created. The authorized implementation subsequently completed these items as recorded in AI Entry 7.

## Proposed File Creation

The exact Java package/file layout is a recommendation:

- `pom.xml` with Maven Compiler Plugin, `maven.compiler.release=21`, JUnit 5, and pinned compatible plugin/dependency versions.
- `mvnw`, `mvnw.cmd`, and `.mvn/wrapper/` files supplied by Maven Wrapper.
- `config/courseflow.properties`
- `src/main/java/.../CourseConfiguration.java`
- `src/main/java/.../CourseConfigurationLoader.java`
- `src/main/java/.../RegistrationStatus.java`
- `src/main/java/.../OperationResult.java`
- `src/main/java/.../Offering.java`
- `src/main/java/.../Learner.java`
- `src/main/java/.../Enrollment.java` if a distinct record is useful; otherwise store active learner IDs directly.
- `src/main/java/.../WaitlistEntry.java`
- `src/main/java/.../RegistrationService.java`
- `src/main/java/.../InMemoryRegistrationStore.java`
- `src/main/java/.../Main.java` (thin CLI)
- `src/test/java/.../RegistrationServiceTest.java`
- `src/test/java/.../RegistrationConcurrencyTest.java`
- `src/test/java/.../CourseConfigurationLoaderTest.java`
- `README.md` implementation setup/run instructions
- `DESIGN.md` or equivalent bounded design specification
- `AI_USAGE.md` prompt/use record

Planning-stage status: no application file was authorized before the project owner's separate implementation approval. This gate was satisfied on 2026-12-10; the planned application files have since been implemented within the approved scope.

## Implementation Phases

### Phase 1 - Project and domain foundation

Objective: establish a minimal runnable project and explicit data model.

Tasks:
- Implement the approved application/enrollment, prerequisite, waitlist-cancellation, priority, and vacancy rules in this plan.
- Apply approved technical decisions A-1 through A-5; separate implementation authorization was a prerequisite and was granted on 2026-12-10.
- Create Maven Wrapper/build setup targeting Java 21 and add JUnit 5 with pinned compatible versions.
- Load and validate external offering configuration before creating the offering, store, or service.
- Create offering, learner, waitlist entry, and store types.

Dependencies: separate explicit project-owner authorization to begin implementation (satisfied 2026-12-10).

Verification:
- Build succeeds.
- Model/state invariants can be initialized predictably.

Completion:
- One offering, learner prereqs, capacity, enrollment, and ordered waitlist exist.
- Missing or invalid external configuration prevents startup; valid configuration initializes the offering.

### Phase 2 - Enrollment and waitlist operations

Objective: implement enrollment and full-capacity waitlist behavior.

Tasks:
- Implement eligibility, duplicate detection, capacity checks, and outcome values.
- Ensure no mutation on failure.

Dependencies: Phase 1.

Verification:
- Unit tests for available capacity, full capacity, duplicates, prereqs, and invalid enrollment.

Completion:
- Enrollment and waitlist invariants pass focused tests.

### Phase 3 - Drop and promotion

Objective: implement atomic drop and FIFO promotion.

Tasks:
- Implement enrolled learner drop.
- Implement promotion under approved waitlist policy.
- Recheck eligibility at promotion time.

Dependencies: Phase 2.

Verification:
- Drop, repeated drop, FIFO, ineligible-front, and failed-operation tests.

Completion:
- Drop and promotion preserve all invariants.

### Phase 4 - CLI and runnable demonstration

Objective: provide a small usable entry point.

Tasks:
- Implement CLI or equivalent minimal runner.
- Display clear outcomes and state.
- Document setup/run commands.

Dependencies: Phase 3.

Verification:
- Manual smoke test plus automated CLI/service integration test if practical.

Completion:
- Feature can be run and demonstrated without infrastructure.

### Phase 5 - Concurrency and edge testing

Objective: verify the project-owner-selected A-4 safeguard under relevant request overlap.

Tasks:
- Add focused supplementary tests for competing final-seat applications and concurrent duplicate drops.
- Verify competing applications for the final seat and concurrent duplicate drops through the shared synchronization boundary.
- Stress duplicate enrollment/drop scenarios within one process.

Dependencies: Phases 2-3.

Verification:
- Capacity never exceeds limit.
- Waitlist has no duplicates.
- Drop/promotion leaves consistent state.
- TC-17 through TC-19 verify A-4; these tests are not unconditional requirements in source AC-6 because no starter concurrency pattern existed.

Completion:
- Focused supplementary concurrency tests pass and verify the approved synchronization behavior.

### Phase 6 - Documentation and final verification

Objective: complete all project deliverables and engineering verification.

Tasks:
- Write design specification.
- Write AI prompt/use record with real evidence.
- Update setup/run instructions and limitations.
- Run independent verification and record actual commands/results.

Dependencies: Approved implementation complete.

Verification:
- Acceptance matrix is satisfied.
- Worktree contains only intended source/docs/build files.
- No secrets or fabricated evidence.

Completion:
- Implementation and all deliverables are runnable and reviewed.

## Definition of Done

- One offering supports enroll, waitlist, drop, and promotion.
- All invariants hold for tested scenarios.
- The approved waitlist policy is applied consistently.
- Course-specific identity, capacity, and prerequisite IDs are externally configured and validated at startup; eligibility remains fixed.
- Complete Maven build and tests pass on JDK 21 using `maven.compiler.release=21`; Java 21 API use and bytecode compatibility are verified.
- CLI remains a thin adapter over the registration service, and explicit result values cover normal business outcomes.
- Registration state is process-local; a restart initializes empty registration state and reloads course configuration.
- Focused automated tests pass.
- Setup/run instructions are accurate.
- AI use evidence and independent verification are candid.
- No excluded feature or infrastructure is added.

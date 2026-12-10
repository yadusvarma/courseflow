# 06 - Engineering Risk Register

## Requirements Interpretation Risks

These are ambiguities or supplementary decisions, not unimplemented source requirements.

| Risk / ambiguity | Assessment boundary | Project-owner resolution and verification |
|---|---|---|
| "A learner may enroll only once" may mean a lifetime limit or one active enrollment at a time. | The source does not clarify whether voluntary drop permits a later application. | D-2 selects at most one active enrollment, permits a fresh eligible application after drop, and grants no previous priority. The lifetime interpretation was also possible. TC-24 verifies the selected behavior; implementation behavior is unchanged. |
| Prerequisite representation, ALL/ANY semantics, and completion-data source are unspecified. | The source requires prerequisite-based eligibility and expects assumptions, but defines no academic record model or integration. | D-3 selects prerequisite-ID sets with ALL semantics. The prototype takes learner completion data as input and does not integrate an authoritative academic record system. |
| The source requires choosing skip or retain for an ineligible waiter, but not every consequence of skipping. | Permanent cancellation and loss of queue position are not explicit source rules. | D-4 interprets skip as permanent removal; becoming eligible later requires a fresh application and new queue position. TC-09, TC-10, TC-22, and TC-23 verify this choice. |
| Priority between existing waiters and new eligible applicants is unspecified when capacity is available. | The source requires FIFO promotion of the earliest eligible waiter, not this additional ordering. | D-5 gives existing eligible waiters priority; TC-20 verifies the selected ordering. |
| Vacant-seat handling when no eligible waiter can be promoted is unspecified. | The source does not name Option A or Option B. | D-6 selects Option A, consistent with the source's available-capacity criterion; TC-10 and TC-21 verify it. |
| AC-5 does not explicitly prohibit unrelated promotions or queue cleanup during invalid requests. | Source requires clear results and no corruption, not strict request isolation. | The owner selected the stronger no-unrelated-mutation safeguard; TC-25 verifies it. |

## Technical Risks

| Risk | Impact | Mitigation |
|---|---|---|
| No starter project existed at planning time | The approved architecture and build/test setup had to be established during implementation. | Resolved in the completed implementation using approved A-1 through A-5; retain the bounded service/CLI architecture. |
| Java 21 compatibility is assumed from a JDK 23 development environment | Compilation under JDK 23 alone may use newer APIs or produce bytecode that cannot run on Java 21. | Compile with Maven `maven.compiler.release=21` and run the complete build and tests using an actual JDK 21 runtime. |
| Maven distribution, plugins, or dependencies do not support Java 21 | Build or test execution may fail on the minimum runtime or become non-reproducible. | Pin Maven Wrapper distribution, compiler/test plugins, and dependencies to versions verified with Java 21; record actual compatibility checks. |
| Configuration file is missing or malformed | The service cannot initialize with valid offering rules. | Validate required values at startup and fail with a clear diagnostic; do not silently use defaults. |
| Invalid course capacity is configured | Capacity invariants cannot be guaranteed. | Require a valid positive integer before creating the offering or service. |
| Prerequisite IDs are inconsistent or malformed | Eligibility may be evaluated against unintended identifiers. | Parse and normalize IDs consistently; reject malformed entries before startup. |
| Configuration changes during execution | Runtime rules could differ from the initialized offering. | Load once and keep configuration immutable for the process lifetime; restart is required for changes. |
| Configuration data is confused with eligibility policy | Scope could expand into a generic rules engine or variable prerequisite semantics. | Configure course-specific IDs only; keep the ALL-prerequisites eligibility algorithm fixed. |
| In-memory registration state disappears after restart | Enrollments and waitlist registrations are lost and cannot be restored. | Document the volatile process-local limitation; reload only offering configuration at startup; do not add registration persistence. |
| Eligibility may change after waitlist admission | A previously eligible waiter could become ineligible before a seat is allocated. | Recheck immediately before promotion; cancel/remove the ineligible entry and continue FIFO. |
| Application and enrollment may be conflated | Rejected applications could incorrectly consume capacity or create waitlist state. | Keep an application attempt distinct from active enrollment and waitlist registration; test rejected state. |
| Reapplication may restore stale priority | A learner who dropped or was canceled could bypass current waiters. | Treat reapplication as a fresh request and assign a new tail position if waitlisted. |
| Synchronization covers only individual collection updates or service instances use separate locks | Concurrent operations may exceed capacity, duplicate registration, or expose partial drop/promotion state. | AC-6's concurrency instruction is conditional on a supplied starter already using concurrent requests. Initial discovery found no starter or concurrency pattern; A-4 nevertheless selects shared operation-level in-process synchronization as an additional safeguard, verified by TC-17 through TC-19. |
| CLI accumulates service responsibilities | Business rules may diverge between CLI and service tests. | Keep CLI limited to input, service invocation, and result/status presentation; test business rules directly through the service. |
| No existing test framework existed at planning time | A test suite and conventions had to be established during implementation. | Resolved by the completed JUnit 5/Maven setup; acceptance evidence is recorded in AI Entry 7 and updated lifecycle verification in AI Entry 8. |
| Promotion implementation could partially mutate state | Drop and promotion could leave the offering inconsistent after a failure. | Use one atomic service/store transition or a rollback mechanism. |

## Technical Decision Status

Project-owner decisions D-1 through D-7 and A-1 through A-5 are approved. The implementation authorization gate was satisfied on 2026-12-10. The approved implementation is complete and has undergone final review; the recorded acceptance suite reports 27 passing tests with zero failures or errors. Java 21 build, synchronization, CLI separation, restart behavior, atomic rollback, and configuration lifecycle checks are documented in AI Entries 7 and 8. Remaining delivery step: feature-branch pull request and review. The technical limitations below remain applicable.

## Project-Owner Engineering Decisions and Trade-Offs

The following are owner-selected technical or policy choices; none should be read as additional source acceptance criteria.

| Decision | Benefit | Cost | Status |
|---|---|---|---|
| Java 21 minimum runtime and release target; Maven Wrapper and JUnit 5 | Reproducible build and verification against the minimum supported Java platform. | Requires JDK 21 CI/local verification and pinned compatible tool versions. | APPROVED |
| Service-centric architecture with thin CLI | Keeps business rules in one testable service while providing a runnable demonstration. | CLI is not a network or multi-user interface. | APPROVED |
| Explicit `RegistrationStatus` and immutable `OperationResult` | Makes expected operation outcomes clear and testable. | Requires stable status mapping and optional metadata handling. | APPROVED |
| Shared synchronized operation boundary (A-4) | Additional safeguard against in-process lost updates, over-capacity enrollment, and partial visibility; not unconditionally required by source AC-6. | Serializes state operations and is not distributed. | APPROVED |
| In-memory registration store | Minimal and aligned with the bounded prototype. | Registration state is volatile and lost on restart. | APPROVED |
| Existing eligible waiter priority | Prevents eligible waiters being bypassed. | Requires queue processing before allocating a vacant seat to a new applicant. | APPROVED |
| Cancel/remove ineligible waiter | Prevents stale ineligible entries from blocking eligible learners. | Canceled learner must reapply to receive a new queue position. | APPROVED |
| Vacant-seat Option A | Allows new eligible applicants to use seats when no waiter is eligible. | Does not reserve capacity for currently ineligible entries. | APPROVED |
| External Java properties for offering data | Capacity and prerequisites can change without Java source edits or recompilation. | Startup validation is required; restart is needed to apply changes. | APPROVED |

## Potential Edge Cases

- Offering capacity already zero or negative.
- Null or unknown learner.
- Duplicate active enrollment and waitlist registration across repeated calls.
- Learner in both waitlist and enrollment due to prior state corruption.
- Multiple seats are available while eligible waiters remain.
- Drop of a promoted learner.
- Drop and enrollment overlap.
- A waitlisted learner becomes ineligible before promotion and is canceled/removed.
- A previously rejected or canceled learner applies again after satisfying prerequisites.
- A learner who drops and reapplies must not regain previous priority.
- No eligible waiter remains, so Option A allows a valid new applicant to use vacant capacity.
- Operation failure midway through drop/promotion.

## Recorded Implementation Verification

The complete Maven build and test suite was run on JDK 21 with `maven.compiler.release=21`; the recorded result is 27 passing tests, zero failures, and zero errors. Recorded verification also covers the pinned Maven build, CLI/service boundary, concurrent final-seat and duplicate-drop behavior, atomic rollback, and configuration reload with volatile registration state. See AI Entries 7 and 8 for actual commands and evidence.

Business decisions D-1 through D-7 and technical decisions A-1 through A-5 remain approved and unchanged. Project-owner authorization was granted on 2026-12-10, and the approved implementation is complete. The remaining project step is its feature-branch pull request and review.

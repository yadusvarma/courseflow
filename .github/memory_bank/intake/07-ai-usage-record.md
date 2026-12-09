# 07 - AI-Assisted Engineering Activity and Verification Log

## Purpose

This log provides traceability for AI-assisted engineering work: what was requested, what was recommended, what changed, and how the outcome was independently reviewed and verified.

No AI interaction or verification result is recorded until it actually occurs. The log must remain an honest engineering artifact rather than an inferred or generated activity history.

## Entry Template

Copy the following structure for each meaningful engineering interaction:

```markdown
### AI Entry N

- Date/time:
- Engineering task:
- Prompt provided (sanitized):
- AI recommendation or response summary:
- Decision: Accepted / Modified / Rejected
- Files and decisions affected:
- Independent review:
- Verification method:
- Actual evidence:
- Outcome:
```

## Prompt Guidelines

Prompts must:

- Avoid credentials, secrets, personal data, and unnecessary sensitive information.
- State the relevant project requirement and repository context.
- Define the approved engineering scope.
- Request changes or analysis within that scope.

## Independent Verification Guidelines

Every accepted or modified AI recommendation must receive independent engineering review and at least one relevant verification method:

- A focused automated test.
- A build or CLI command.
- A code review against the requirement.
- A state/invariant assertion.
- A source diff inspection.
- A reproducible manual behavior check.

Do not claim verification if it has not occurred.

## Current Planning Log

### AI Entry 1

- Date/time: 2026-12-10
- Engineering task: Establish project requirements and repository engineering context.
- Prompt provided (sanitized): Analyze the source requirements brief and repository; prepare a project-centric memory bank without implementing source code.
- AI recommendation or response summary: The repository has no starter implementation. The project should use a minimal service/CLI approach with an in-memory store and preserve unresolved business decisions.
- Decision: Accepted for planning; no implementation recommendation is approved.
- Files and decisions affected: Memory-bank overview, requirements, repository discovery, decision register, implementation plan, test specification, risk register.
- Independent review: Repository structure and source requirements were inspected against the generated documentation.
- Verification method: Markdown file inspection and prohibited-terminology search.
- Actual evidence: Planning-stage documentation files and repository discovery findings.
- Outcome: Planning documentation established. Application behavior and implementation remain unverified.

### AI Entry 2

- Date/time: 2026-12-10
- Engineering task: Reconcile vacancy priority, enrollment validation order, and related requirements/design/test documentation.
- Prompt provided (sanitized): Review the existing project documents and document both vacant-seat policies, mark the preferred option pending approval, and specify validation before promotion side effects.
- AI recommendation or response summary: Give eligible existing waitlisted learners priority. Recommend allowing a valid new eligible learner to take a vacancy only when no waiter is eligible; retain the alternative of reserving capacity. Validate request, identity, duplicate state, and prerequisites before any promotion side effect.
- Decision: Modified; recorded as an unapproved recommendation with both alternatives retained.
- Files and decisions affected: Repository README; memory-bank overview, requirements, repository discovery, decision register, implementation plan, test specification, and risk register. At the time of this entry, pending decisions A-9 through A-12 covered priority, eligibility triggers, vacancy policy, and reserved-seat request handling.
- Independent review: Cross-checked the updated requirements, diagrams, decisions, test cases, risks, and document references for consistency. The source requirements brief was not available at its recorded repository path during this review.
- Verification method: Markdown review, searches for obsolete terminology and duplicate option labels, and checks for memory-bank document presence and worktree scope.
- Actual evidence: Nine memory-bank Markdown files were present; no prohibited examination-oriented wording was found; no application or build files were modified.
- Outcome: Documentation refined. No business decision was approved, and no application behavior was implemented or tested.

### AI Entry 3

- Date/time: 2026-12-10
- Engineering task: Apply final README, memory-bank heading, and atomic promotion-failure test wording corrections.
- Prompt provided (sanitized): Inspect the specified documents, make only the approved documentation corrections, review verification evidence, and preserve all pending decisions.
- AI recommendation or response summary: Use one combined memory-bank heading, state complete rollback expectations when promotion failure is injected, and broaden the root README implementation gate.
- Decision: Accepted and applied as documentation changes.
- Files and decisions affected: `README.md`, `.github/memory_bank/README.md`, `.github/memory_bank/intake/05-acceptance-test-matrix.md`, and this log. No business decision status was changed.
- Independent review: Read the five requested files before editing; checked the updated sentences and TC-26 against the requested wording.
- Verification method: `git diff --check`; `rg -n "^# " .github/memory_bank/README.md`; `rg -n "TC-26" .github/memory_bank/intake/05-acceptance-test-matrix.md`; `rg -n "Business-rule and implementation decisions remain subject to explicit approval" README.md`; case-insensitive prohibited-terminology search under `.github/memory_bank`; `Get-ChildItem -Recurse -File .github\memory_bank -Filter '*.md' | Measure-Object`; `git status --short --untracked-files=all`.
- Actual evidence: Whitespace check passed; the memory-bank README has one top-level heading; TC-26 explicitly requires a failure outcome, retaining the dropped learner's enrollment, unchanged waitlist, no partial state, and preserved invariants; README contains the broader approval gate; prohibited terminology search returned no matches; nine memory-bank Markdown files were counted; 15 pending markers remained in the decision register. Git status showed `README.md` modified and the previously untracked `.github/memory_bank/` and `.idea/` content. No application source changes were made.
- Outcome: Documentation corrections verified. No application build or tests were run.

### AI Entry 4

- Date/time: 2026-12-10
- Engineering task: Align the engineering memory bank with the project owner's final application, enrollment, prerequisite, waitlist, vacancy, and reapplication decisions.
- Prompt provided (sanitized): Update the project overview, requirements, decision register, implementation plan, acceptance test matrix, and risk register to reflect the authoritative owner decisions; keep the work documentation-only.
- AI recommendation or response summary: Model applications as requests distinct from active enrollment; permit repeat applications after rejection or voluntary drop; enforce the approved prerequisite set; cancel/remove newly ineligible waitlist registrations and continue FIFO; prioritize existing eligible waiters; apply vacant-seat Option A.
- Decision: Accepted as explicit project-owner decisions, replacing prior pending recommendations.
- Files and decisions affected: `00-project-overview.md`, `01-requirements-analysis.md`, `03-assumptions-and-decisions.md`, `04-implementation-plan.md`, `05-acceptance-test-matrix.md`, and `06-risks-and-open-questions.md`. The root `README.md` and memory-bank README retain the separate implementation-authorization gate.
- Independent review: Cross-checked application request ordering, waitlist admission, cancellation and FIFO scanning, drop/reapplication, vacancy handling, invariants, test scenarios, and decision statuses across the documents. The source requirements brief was not available at its recorded repository path; the project-owner decisions supplied in this session were treated as authoritative.
- Verification method: Read the revised documents; searched current business-rule documents for ineligible-waiter retention and checked the decision register's Option B status; reviewed decision statuses, test-case mappings, and worktree scope; ran `git diff --check`.
- Actual evidence: Current business-rule documents require canceling/removing ineligible waitlist registrations; the decision register explicitly marks Option B as not applicable. D-1 through D-6 are approved and remaining technical decisions are pending. The test matrix maps the approved owner decisions to TC-01 through TC-26. `git diff --check` passed. No application source, build configuration, dependencies, or Git configuration were changed.
- Outcome: Memory-bank documentation aligned. No application implementation, build, or runtime tests were performed.

### AI Entry 5

- Date/time: 2026-12-10
- Engineering task: Correct the enrollment-flow priority loop and TC-10 invariant mapping; document approved D-7 external course configuration across the overview, requirements, architecture, tests, and risks.
- Prompt provided (sanitized): Make documentation-only corrections; add the approved Java properties configuration decision and startup validation/lifecycle requirements; retain the fixed all-prerequisites eligibility algorithm and pending technical approvals.
- AI recommendation or response summary: Recheck the waitlist after every promotion while capacity remains; load and validate immutable offering configuration before service initialization; keep registration operations independent of configuration I/O.
- Decision: Applied as documentation refinements consistent with the project owner's approved decision.
- Files and decisions affected: `00-project-overview.md`, `01-requirements-analysis.md`, `03-assumptions-and-decisions.md` (D-7), `04-implementation-plan.md`, `05-acceptance-test-matrix.md`, `06-risks-and-open-questions.md`, and this log. Other requested files were inspected but not changed.
- Independent review: Reviewed the revised enrollment and drop diagrams against FIFO priority and promotion rules; checked TC-10's mapping against the invariant definitions; cross-checked configuration requirements, startup sequence, component boundaries, tests, risks, and the approval status of A-1 through A-5.
- Verification method: Reviewed the resulting documentation; searched for D-7, configuration lifecycle/validation terms, test IDs, and decision statuses; compared the final worktree path list with the initial status; checked Markdown trailing whitespace and sequential test IDs; ran `git diff --check`.
- Actual evidence: The edited Markdown files had no trailing whitespace; test IDs TC-01 through TC-35 were present sequentially; `git diff --check` passed; searches found D-7 and the configuration/startup/restart requirements in the intended documents. A-1 through A-5 were pending at the time of this entry and were later approved in AI Entry 6. The final worktree path list matched the initial status, so no additional paths changed. No application build or tests were run.
- Outcome: Documentation-only update. No application code, build, dependencies, or application tests were created or run. Implementation remains subject to separate explicit authorization.

### AI Entry 6

- Date/time: 2026-12-10
- Engineering task: Record project-owner approval of technical decisions A-1 through A-5 and align the engineering baseline documentation and acceptance tests.
- Prompt provided (sanitized): Update the decision register, requirements, implementation plan, acceptance tests, risk register, repository/overview references, and READMEs to record Java 21 compatibility, Maven Wrapper/JUnit 5, service plus thin CLI, explicit operation results, shared synchronization, and in-memory persistence; preserve D-1 through D-7 and the implementation-authorization gate.
- AI recommendation or response summary: Document the Java 21 `--release` baseline distinctly from the IntelliJ JDK 23 fact; centralize business rules in the service; use the approved immutable result shape; synchronize complete operations and reads; keep registration state volatile while reloading external course configuration at startup.
- Decision: Applied as explicit project-owner technical decisions; A-1 through A-5 are approved.
- Files and decisions affected: `README.md`, `.github/memory_bank/README.md`, and intake documents `00-project-overview.md` through `07-ai-usage-record.md` as needed. D-1 through D-7 were retained unchanged in meaning.
- Independent review: Cross-checked the technical baseline across the decision register, requirements, architecture, test matrix, risks, overview, repository discovery, and both READMEs. Confirmed Java 21 versus JDK 23 roles, result statuses, complete-operation synchronization, process-local registration state, and separate startup-loaded configuration.
- Verification method: Searched the documentation for obsolete Java 11/22/23 runtime targets and pending A-1 through A-5 statuses; checked decision rows, Java baseline references, and sequential test IDs; compared worktree paths to initial status; checked Markdown trailing whitespace, `git diff --check`, implementation authorization wording, and absence of application/build/config files.
- Actual evidence: Seven D decisions and five A decisions are present and approved; TC-01 through TC-39 are sequential. Searches found no Java 11/22 or Java 23 runtime/target requirement. Java 23 appears as the IntelliJ environment and optional build host, with Java 21 release target retained. Markdown trailing-whitespace checks and `git diff --check` passed. Root and memory-bank README retain the separate implementation gate. Worktree paths match the initial status; no `pom.xml`, Maven Wrapper, source directory, or `config/courseflow.properties` was created. No build or application tests were run.
- Outcome: Documentation-only alignment. These decisions do not authorize application implementation.

Entries 1–6 record planning and documentation activity only; implementation activity and application verification are recorded in Entry 7.

### AI Entry 7

- Date/time: 2026-12-10
- Engineering task: Implement the owner-authorized CourseFlow application, Java 21 build, CLI, external configuration, atomic registration workflows, tests, and delivery documentation.
- Prompt provided (sanitized): Implement the approved D-1 through D-7 and A-1 through A-5 decisions and TC-01 through TC-39 in this repository; use Java 21, Maven Wrapper, JUnit 5, a service with a thin CLI, external startup configuration, staged atomic state transitions, and a real TC-26 rollback test; preserve user changes and do not commit.
- AI recommendation or response summary: Use immutable domain/configuration/result values, one store-owned lock shared by all service instances, copy-on-write registration state, and a single state-reference commit after invariant checks. Keep configuration startup-only and registration state in memory.
- Decision: Accepted within the approved scope. A package-private promotion hook was added solely to inject the TC-26 recoverable failure. A package-private waitlisted-learner refresh method supports deterministic verification of eligibility rechecking without adding a CLI feature.
- Files and decisions affected: Added `pom.xml`, Maven Wrapper files, `config/courseflow.properties`, Java application/domain/service/CLI classes under `src/main/java/com/courseflow/`, four JUnit test classes under `src/test/java/com/courseflow/`, and `DESIGN.md`. Updated `.gitignore`, `README.md`, and this AI usage record. Existing memory-bank and `.idea/` user changes were preserved. No approved business or technical decision was changed.
- Independent review: No separate human review was performed. The implementation was checked directly against the approved decision register and acceptance matrix; critical service, store, configuration, CLI, and TC-26 test code were inspected after implementation.
- Verification method: Ran the Maven Wrapper build and tests under Temurin JDK 21; ran the packaged CLI against valid configuration; attempted startup with invalid external configuration; inspected generated class bytecode; ran `git diff --check`; reviewed working-tree scope.
- Actual evidence: `.\mvnw.cmd -version` reported Apache Maven 3.9.9 on Temurin OpenJDK 21.0.13.1. Final `.\mvnw.cmd -B clean verify` passed: 25 tests, 0 failures, 0 errors, 0 skipped; compiler output confirmed `javac [debug release 21]`; `javap -verbose` reported class-file major version 65. The CLI smoke test enrolled ALPHA, BETA, and GAMMA, waitlisted DELTA, then dropped ALPHA and promoted DELTA; status showed BETA, GAMMA, and DELTA enrolled with an empty waitlist. Starting the packaged application with a configuration missing `course.capacity` exited with code 1 and reported `ConfigurationException: Missing required setting: course.capacity.` `git diff --check` passed. No JDK 23 run was performed. An initial wrapper-generation invocation with `-Dmaven=3.9.9` exited with an unknown lifecycle phase `.9.9` after creating the wrapper files; the distribution URL was explicitly pinned to Maven 3.9.9, and the resulting wrapper was subsequently confirmed and used successfully. No commit, push, merge, or branch operation was performed.
- Outcome: Application implementation and Java 21 build/test verification completed. Registration data remains volatile; external configuration is loaded at process startup. The final worktree also contains the pre-existing README modification and untracked memory-bank and `.idea/` content; these were preserved.

### AI Entry 8

- Date/time: 2026-12-10
- Engineering task: Close targeted post-implementation coverage and acceptance-matrix accuracy gaps for configuration lifecycle and reachable waitlist scenarios.
- Prompt provided (sanitized): Add temporary-file TC-35/TC-39 tests through actual startup composition; analyze TC-20/TC-25 reachability without changing service behavior; correct the matrix and record actual complete Java 21 verification.
- AI recommendation or response summary: Reuse the startup factory with a package-private `Path` overload; test that a running service retains its startup configuration and a newly composed service reloads changed external properties with empty in-memory registration state. Document that vacancy-plus-eligible-waiter is unreachable through public operations because successful drops and valid applications reconcile waiters before commit.
- Decision: Accepted within the strict scope. `RegistrationService`, `InMemoryRegistrationStore`, CLI, configuration rules, business logic, atomicity, and locking were not changed. The TC-20 service test was renamed to describe the actual drop-then-apply sequence. TC-25 assertions explicitly verify invalid, duplicate, and ineligible requests leave the full offering and eligible waitlist unchanged.
- Files affected: Modified `src/main/java/com/courseflow/Main.java` only to delegate the existing startup factory to a package-private `Path` overload; added `src/test/java/com/courseflow/ApplicationConfigurationLifecycleTest.java`; adjusted scenario assertions/naming in `src/test/java/com/courseflow/RegistrationServiceTest.java`; corrected TC-20, TC-25, TC-27, TC-35, TC-36, TC-39 and the test-matrix introduction in `.github/memory_bank/intake/05-acceptance-test-matrix.md`; appended this entry. No dependency or plugin versions changed.
- Independent review: No separate human review was performed. Inspected the public application/drop transitions and the modified test preconditions against the service behavior; confirmed both lifecycle tests use `@TempDir` files and the actual `Main.createService(Path)` startup composition.
- Verification method: Ran `.\mvnw.cmd -version`, `.\mvnw.cmd -B clean verify` with JDK 21, and `git diff --check`; reviewed the final changed-path scope and confirmed no `pom.xml` or wrapper-version changes.
- Actual evidence: Maven Wrapper reported Apache Maven 3.9.9 and Eclipse Temurin OpenJDK 21.0.13.1. The clean verify completed successfully with 27 tests, 0 failures, 0 errors, and 0 skipped. The compiler reported `javac [debug release 21]`. Both new lifecycle tests passed; the existing TC-26 rollback and three concurrency tests also passed in the full suite. `git diff --check` passed. JDK 23 was not used. No commit or other Git history operation was performed.
- Outcome: The requested lifecycle coverage and reachable-state documentation corrections are complete. Remaining limitation: TC-20's hypothetical persistent vacancy with an eligible waiter is not directly constructible through supported public service operations; its reachable immediate-promotion sequence is tested instead.

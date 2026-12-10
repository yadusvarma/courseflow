# 07 - AI-Assisted Engineering Activity and Verification Log

## Purpose and Record-Keeping

This log records the project owner's engineering work, instructions to GitHub Copilot Agent, Agent contributions, the project owner's assessment of the results, and supporting verification evidence. Prompt descriptions are non-verbatim summaries unless explicitly labelled as verbatim; no verbatim prompt excerpts are reproduced here.

The assessment brief was supplied separately from the repository. When an entry says that the source brief was unavailable at its recorded repository path, that refers only to the file's location in the repository at that point. It does not mean that the brief was never supplied or reviewed.

## Project Owner Review and AI-Assisted Engineering Workflow

The project owner retained responsibility for interpreting requirements, deciding architecture and business/technical rules, controlling scope, and accepting deliverables. Before preparing each task-specific instruction, the owner examined the relevant assessment requirements, project documents, repository state, implementation changes, or test evidence, then identified the work or correction needed. Instructions to GitHub Copilot Agent followed that review and the owner's decision; they were not substitutes for the owner's engineering judgement.

Throughout the exercise, the project owner revisited requirements, assumptions, approved decisions, implementation planning, risks, acceptance criteria, test coverage, implementation changes, and final documentation consistency. Documents reviewed included `00-project-overview.md`, `01-requirements-analysis.md`, `02-repository-discovery.md`, `03-assumptions-and-decisions.md`, `04-implementation-plan.md`, `05-acceptance-test-matrix.md`, `06-risks-and-open-questions.md`, this record, `.github/memory_bank/README.md`, the root `README.md`, and `DESIGN.md`. These reviews informed task-specific instructions and follow-up corrections as the project evolved; they were not limited to final submission.

GitHub Copilot Agent acted as an engineering assistant and execution tool, not as the decision-maker or project owner. The project owner assessed each result, directed further changes where needed, and required appropriate checks. An Agent report of completion alone was not treated as verification. Human review and technical verification are recorded separately below.

## Entry Conventions

- **Project owner instruction to GitHub Copilot Agent (non-verbatim summary):** A concise summary of the task instruction prepared by the owner after reviewing the relevant work. Exact prompt text is not reproduced.
- **Project owner review and decision:** What the owner examined and decided before the task.
- **GitHub Copilot Agent contribution:** What the Agent was asked to do and changed.
- **Project owner assessment of the result:** The owner's review of the result and any follow-up direction.
- **Verification evidence:** Checks actually performed and observed results. This does not substitute for or imply a human code review.

## Planning and Requirements Activities

### AI Entry 1

- Date/time: 2026-12-10
- Engineering task: Establish project requirements and repository engineering context.
- Project owner review and decision: The owner examined the supplied assessment requirements and repository context, then decided to create a project-specific memory bank and prohibit implementation at this planning stage.
- Project owner instruction to GitHub Copilot Agent (non-verbatim summary): Analyze the assessment requirements and repository, then prepare a project-centric memory bank without implementing source code.
- GitHub Copilot Agent contribution: Summarized the repository as lacking a starter implementation and drafted a minimal service/CLI direction with an in-memory store while identifying business decisions for resolution.
- Decision: Accepted for planning only; no implementation recommendation or business rule was approved by this activity.
- Files and decisions affected: Memory-bank overview, requirements, repository discovery, decision register, implementation plan, test specification, and risk register.
- Project owner assessment of the result: The owner reviewed the generated project documentation against the requirements and repository context. The planning-only boundary was retained.
- Verification evidence: Markdown inspection and prohibited-terminology search; repository discovery findings were recorded in the memory bank.
- Outcome: Planning documentation established. Application behavior and implementation were not yet verified.

### AI Entry 2

- Date/time: 2026-12-10
- Engineering task: Reconcile vacancy priority, enrollment validation order, and related requirements/design/test documentation.
- Project owner review and decision: The owner reviewed the existing project documents and identified unresolved vacancy and request-order rules. The owner directed documentation of both options and requested a recommendation remain pending approval.
- Project owner instruction to GitHub Copilot Agent (non-verbatim summary): Review the project documents, document both vacant-seat policies, mark the preferred option pending approval, and specify validation before promotion side effects.
- GitHub Copilot Agent contribution: Recommended priority for eligible waitlisted learners and Option A for an eligible applicant when no waiter is eligible, while retaining the alternative policy and validation ordering for owner review.
- Decision: Modified; recorded as an unapproved recommendation with both alternatives retained.
- Files and decisions affected: Repository README; memory-bank overview, requirements, repository discovery, decision register, implementation plan, test specification, and risk register. Pending decisions A-9 through A-12 at that time covered priority, eligibility triggers, vacancy policy, and reserved-seat request handling.
- Project owner assessment of the result: The owner cross-checked the revised requirements, diagrams, decisions, test cases, risks, and document references. The assessment brief had been supplied separately; the statement that it was not available at its recorded repository path referred only to its absence from that repository location during this review.
- Verification evidence: Markdown review, searches for obsolete terminology and duplicate option labels, and checks for memory-bank document presence and worktree scope. Nine memory-bank Markdown files were present; no prohibited examination-oriented wording was found; no application or build files were modified.
- Outcome: Documentation refined. No business decision was approved and no application behavior was implemented or tested.

### AI Entry 3

- Date/time: 2026-12-10
- Engineering task: Apply final README, memory-bank heading, and atomic promotion-failure test wording corrections.
- Project owner review and decision: The owner identified specific documentation inconsistencies: the memory-bank heading, rollback expectations for injected promotion failure, and the scope of the README authorization gate.
- Project owner instruction to GitHub Copilot Agent (non-verbatim summary): Inspect the specified documents, make only the approved documentation corrections, review verification evidence, and preserve pending decisions.
- GitHub Copilot Agent contribution: Combined the memory-bank heading, clarified complete rollback expectations for TC-26, and broadened the root README implementation gate.
- Decision: Accepted and applied as documentation changes; no business decision status changed.
- Files and decisions affected: `README.md`, `.github/memory_bank/README.md`, `.github/memory_bank/intake/05-acceptance-test-matrix.md`, and this log.
- Project owner assessment of the result: The owner reviewed the requested files and checked the resulting sentences and TC-26 wording against the requested corrections.
- Verification evidence: `git diff --check`; heading and TC-26 searches; README gate search; case-insensitive prohibited-terminology search; memory-bank Markdown file count; and `git status --short --untracked-files=all`. Whitespace check passed, the memory-bank README had one top-level heading, TC-26 stated the rollback expectations, nine Markdown files were counted, and 15 pending markers remained in the decision register. The worktree showed `README.md` modified and the previously untracked memory-bank and `.idea/` content. No application source changes were made.
- Outcome: Documentation corrections verified. No application build or tests were run.

### AI Entry 4

- Date/time: 2026-12-10
- Engineering task: Align the engineering memory bank with the project owner's final application, enrollment, prerequisite, waitlist, vacancy, and reapplication decisions.
- Project owner review and decision: The owner reviewed the project documents and resolved the outstanding business-rule choices, including application versus enrollment, prerequisite eligibility, ineligible waitlist handling, waiter priority, and vacant-seat Option A.
- Project owner instruction to GitHub Copilot Agent (non-verbatim summary): Update the overview, requirements, decision register, implementation plan, acceptance test matrix, and risk register to reflect those owner decisions while keeping the work documentation-only.
- GitHub Copilot Agent contribution: Updated the named documents to capture the approved owner rules, workflows, invariants, tests, and risks.
- Decision: Accepted as explicit project-owner decisions, replacing prior pending recommendations.
- Files and decisions affected: `00-project-overview.md`, `01-requirements-analysis.md`, `03-assumptions-and-decisions.md`, `04-implementation-plan.md`, `05-acceptance-test-matrix.md`, and `06-risks-and-open-questions.md`. The root README and memory-bank README retained the separate implementation-authorization gate.
- Project owner assessment of the result: The owner cross-checked request ordering, waitlist admission/removal/FIFO scanning, drop/reapplication, vacancy handling, invariants, tests, and decision statuses across the documents. The assessment brief had been supplied separately; its absence at the recorded repository path referred only to the repository location. The owner decisions provided in the project conversation were authoritative for the documented ambiguities.
- Verification evidence: Reviewed the revised documents, searched for ineligible-waiter retention and Option B status, checked decision statuses and test mappings, reviewed worktree scope, and ran `git diff --check`. The then-current documents required canceling/removing ineligible waitlist entries and marked Option B not applicable; TC-01 through TC-26 mapped the approved decisions; the diff check passed. No source, build, dependency, or Git configuration changes were made.
- Outcome: Memory-bank documentation aligned with the owner's decisions. No application implementation, build, or runtime tests were performed.

### AI Entry 5

- Date/time: 2026-12-10
- Engineering task: Correct the enrollment-flow priority loop and TC-10 invariant mapping; document approved D-7 external course configuration.
- Project owner review and decision: The owner reviewed the diagrams, test matrix, configuration requirements, startup sequence, component boundaries, risks, and decision statuses; identified the need to recheck the queue after promotions and to make offering configuration external.
- Project owner instruction to GitHub Copilot Agent (non-verbatim summary): Make documentation-only corrections; add the approved properties configuration, startup validation, and lifecycle requirements; retain the fixed all-prerequisites algorithm and pending technical approvals.
- GitHub Copilot Agent contribution: Revised enrollment flow and TC-10 mapping, and documented external properties loading, immutable configuration, startup validation, and restart behavior across the named project documents.
- Decision: Accepted as documentation refinements consistent with the project owner's approval.
- Files and decisions affected: `00-project-overview.md`, `01-requirements-analysis.md`, `03-assumptions-and-decisions.md` (D-7), `04-implementation-plan.md`, `05-acceptance-test-matrix.md`, `06-risks-and-open-questions.md`, and this log. Other requested files were inspected but not changed.
- Project owner assessment of the result: The owner checked the enrollment/drop diagrams, TC-10 invariant mapping, configuration contract and startup sequence, component boundaries, risks, and approval status of A-1 through A-5.
- Verification evidence: Documentation review, searches for D-7/configuration/startup/restart requirements and test IDs, worktree scope comparison, Markdown whitespace and sequential test-ID checks, and `git diff --check`. At that point TC-01 through TC-35 were sequential and the searched requirements were present. The path list matched the initial status; no application build or tests were run.
- Outcome: Documentation-only update. No application code, build, dependencies, or application tests were created or run.

### AI Entry 6

- Date/time: 2026-12-10
- Engineering task: Record project-owner approval of technical decisions A-1 through A-5 and align the engineering baseline documentation and acceptance tests.
- Project owner review and decision: The owner reviewed the architecture, requirements, test plan, risks, repository findings, and both READMEs; explicitly approved Java 21 compatibility, Maven Wrapper/JUnit 5, service plus thin CLI, explicit operation results, shared synchronization, and in-memory persistence.
- Project owner instruction to GitHub Copilot Agent (non-verbatim summary): Update the decision register, requirements, implementation plan, tests, risks, repository/overview references, and READMEs to record the approved technical baseline while preserving D-1 through D-7 and the separate implementation-authorization gate.
- GitHub Copilot Agent contribution: Aligned the named documentation with the approved A-1 through A-5 baseline and retained Java 23 only as the IDE environment/optional build-host fact.
- Decision: Accepted as explicit project-owner technical decisions; A-1 through A-5 are approved.
- Files and decisions affected: `README.md`, `.github/memory_bank/README.md`, and intake documents `00-project-overview.md` through `07-ai-usage-record.md` as needed. D-1 through D-7 were retained unchanged in meaning.
- Project owner assessment of the result: The owner cross-checked Java 21 versus JDK 23 roles, result statuses, complete-operation synchronization, process-local registration state, and startup-loaded external configuration across the decision register, requirements, architecture, test matrix, risks, overview, repository discovery, and READMEs.
- Verification evidence: Searches for obsolete runtime targets and pending decision statuses; checks of decision rows, Java references, sequential test IDs, worktree paths, Markdown whitespace, `git diff --check`, implementation authorization wording, and absence of application/build/config files. Seven D decisions and five A decisions were approved; TC-01 through TC-39 were sequential. No application build or tests were run during this documentation-only activity.
- Outcome: Documentation-only alignment. These approvals did not themselves grant implementation authorization; a separate project-owner implementation authorization remained the planning gate.

## Authorized Implementation and Follow-up

### AI Entry 7

- Date/time: 2026-12-10
- Engineering task: Implement the owner-authorized CourseFlow application, Java 21 build, CLI, external configuration, atomic registration workflows, tests, and delivery documentation.
- Project owner review and decision: After reviewing the assessment requirements, approved D-1 through D-7 and A-1 through A-5, implementation plan, acceptance matrix, risks, repository state, and available tooling, the owner explicitly authorized implementation. The owner specified the scope and required staged atomicity with a genuine TC-26 rollback test, Java 21 compatibility, startup configuration, CLI/service separation, focused tests, documentation, and preservation of existing changes.
- Project owner instruction to GitHub Copilot Agent (non-verbatim summary): Implement the approved decisions and TC-01 through TC-39 using Java 21, Maven Wrapper/JUnit 5, a service with thin CLI, external configuration, staged atomic state transitions, and TC-26 failure injection; preserve user changes and do not commit.
- GitHub Copilot Agent contribution: Added the application, Maven build/wrapper, properties file, CLI, design and README documentation, and tests. The implementation uses immutable domain/configuration/result values, a shared store lock, and copy-on-write registration state. A package-private promotion hook supports TC-26; a package-private learner refresh seam supports eligibility recheck tests.
- Decision: Accepted within the approved scope. No approved business or technical decision was changed.
- Files and decisions affected: Added `pom.xml`, Maven Wrapper files, `config/courseflow.properties`, Java application/domain/service/CLI classes under `src/main/java/com/courseflow/`, four JUnit test classes under `src/test/java/com/courseflow/`, and `DESIGN.md`; updated `.gitignore`, `README.md`, and this log. Existing memory-bank and `.idea/` user changes were preserved.
- Project owner assessment of the result: The owner examined the implementation and reviewed service, store, configuration, CLI, and TC-26 behavior against the approved decisions and test matrix. The owner evaluated the resulting state transitions and verification evidence; the Agent's completion report alone was not used as acceptance.
- Verification evidence: Maven Wrapper reported Apache Maven 3.9.9 on Temurin OpenJDK 21.0.13.1. `.\mvnw.cmd -B clean verify` passed with 25 tests, 0 failures, 0 errors, and 0 skipped; compiler output confirmed `javac [debug release 21]`; `javap -verbose` reported class-file major version 65. CLI smoke testing enrolled ALPHA, BETA, and GAMMA, waitlisted DELTA, then dropped ALPHA and promoted DELTA; final status showed BETA, GAMMA, and DELTA enrolled and an empty waitlist. Starting the packaged application with configuration missing `course.capacity` exited 1 with `ConfigurationException: Missing required setting: course.capacity.` `git diff --check` passed. No JDK 23 run was performed.
- Historical outcome at the time of this entry: Implementation verification completed and registration state remained volatile. No commit, push, merge, or branch operation had been performed at that time. The wrapper-generation invocation with `-Dmaven=3.9.9` initially failed with unknown lifecycle phase `.9.9` after creating wrapper files; the distribution URL was explicitly pinned to Maven 3.9.9 and the wrapper was subsequently confirmed and used successfully.

### AI Entry 8

- Date/time: 2026-12-10
- Engineering task: Close targeted post-implementation coverage and acceptance-matrix accuracy gaps for configuration lifecycle and reachable waitlist scenarios.
- Project owner review and decision: The owner reviewed the implementation, test matrix, service transition behavior, and previous test evidence; identified that TC-35/TC-39 should exercise actual startup composition and that the TC-20/TC-25 preconditions needed a public-API reachability check. The owner required these corrections without altering registration behavior or architecture.
- Project owner instruction to GitHub Copilot Agent (non-verbatim summary): Add temporary-file lifecycle tests through the actual startup factory; analyze TC-20/TC-25 reachability without changing service behavior; correct the matrix and run the complete Java 21 verification.
- GitHub Copilot Agent contribution: Added a package-private `Path` overload to the startup factory and two `@TempDir` lifecycle tests; adjusted relevant test naming/assertions and corrected TC-20, TC-25, TC-27, TC-35, TC-36, and TC-39 descriptions.
- Decision: Accepted within the strict scope. `RegistrationService`, `InMemoryRegistrationStore`, CLI, configuration rules, business logic, atomicity, and locking were not changed. The reachability analysis found that a committed vacancy with an eligible waiter cannot be produced through the public transitions because drops and valid applications reconcile the waitlist before commit. TC-20 now covers the reachable drop-then-apply sequence; TC-25 asserts that invalid, duplicate, and ineligible requests do not change a full offering with an eligible waiter.
- Files affected: Modified `src/main/java/com/courseflow/Main.java`; added `src/test/java/com/courseflow/ApplicationConfigurationLifecycleTest.java`; adjusted `src/test/java/com/courseflow/RegistrationServiceTest.java`; corrected `.github/memory_bank/intake/05-acceptance-test-matrix.md`; appended this entry. No dependency or plugin versions changed.
- Project owner assessment of the result: The owner reviewed the public transition reasoning, lifecycle test fixtures and startup composition, corrected test preconditions, and updated matrix entries against the approved behavior. The owner confirmed the changes stayed within scope.
- Verification evidence: Maven Wrapper reported Apache Maven 3.9.9 and Eclipse Temurin OpenJDK 21.0.13.1. `.\mvnw.cmd -B clean verify` passed with 27 tests, 0 failures, 0 errors, and 0 skipped; compiler output confirmed `javac [debug release 21]`. Both new lifecycle tests passed; the existing TC-26 rollback test and all three concurrency tests passed in the full suite. `git diff --check` passed. JDK 23 was not used.
- Outcome at the time of this entry: Requested lifecycle coverage and reachability documentation corrections were complete. The hypothetical persistent vacancy with an eligible waiter remained intentionally unconstructed because it is unreachable through supported public operations. No commit or other Git history operation had been performed at that time.

## Subsequent Repository State

After Entries 7 and 8 were recorded, the implementation was committed as `0210097` (`feat: implement core course registration functionality with enrollment, waitlist, and configuration management`). That later repository event does not change the historical statement that no commit had been made at the time of either entry.

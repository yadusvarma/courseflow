# 02 - Repository Discovery

## Discovery Method and Snapshot Status

Repository contents were inspected from the workspace and Git metadata. No source files were modified during discovery. The initial discovery below is a historical snapshot; repository contents can change independently.

## Actual Repository Structure

- At initial discovery, `README.md` contained placeholder project text. It has since been updated to identify CourseFlow.
- The source requirements brief was present in the repository root during initial discovery. At a later review it was unavailable at its previously recorded repository path. This is a repository-location observation, not a claim that the assessment brief was never supplied or examined; the brief's requirements were used, and implementation has since been completed.
- `.gitignore` is a generic Java-oriented ignore file.
- `.idea/` contains IntelliJ IDEA project metadata:
  - JDK 23 is configured.
  - The IDEA module metadata identifies the project as a Java module.
  - The module has no source folder or source content.
- No Maven `pom.xml`, Gradle build file, package manifest, source directory, test directory, or application entry point exists.
- No existing domain models, APIs, persistence layer, database configuration, service interfaces, or test framework is present.
- No existing memory bank exists before this planning exercise.

## Git State at Discovery

- A feature branch was active at initial discovery; the branch was subsequently renamed as part of the CourseFlow identity update.
- Initial repository commit exists.
- The IDE configuration and source requirements brief were untracked at initial discovery.
- The local CourseFlow identity changes and current working-tree state are maintained separately from this historical discovery snapshot.

## Technology Stack

### Confirmed

- The repository has IDE metadata indicating Java/JDK 23.
- Git/Git ignore metadata exists.
- The generic `.gitignore` has Java-oriented patterns.

### Not Present

- Build system.
- Dependency manifest.
- Java package structure.
- Framework.
- Persistence/database technology.
- HTTP server or API framework.
- CLI framework.
- Test framework.
- Existing application or test conventions.

## Starter Project Discovery

**No starter project or relevant implementation was present in the initial discovery snapshot.** The IDE metadata is environment metadata, not a runnable starter. There were no reusable application components.

## Minimal Implementation Approach

The source requirements permit a small service or command-line prototype with an in-memory store when no starter exists.

The source permits a small service or CLI prototype with an in-memory store when no starter exists. The project owner selected a Java service plus thin CLI using Java 21 as the minimum runtime/compiler release, Maven Wrapper, JUnit 5, a synchronized in-memory registration store, and explicit result types. IntelliJ's existing JDK 23 remains a development environment fact. Initial discovery found no existing transaction or concurrency mechanism; synchronization was subsequently selected as an additional project-owner engineering safeguard. The implementation is complete. See `03-assumptions-and-decisions.md` for the owner decisions.

## Reusable Components

At present: **none**.

Potentially reusable repository assets:

- Java/JDK IDE metadata can inform a Java module setup.
- The generic `.gitignore` can accommodate compiled Java output.

No existing component is assumed for domain logic, persistence, locking, API exposure, or testing.

## Existing Implementation Gaps

- No course offering or learner model.
- No prerequisite representation.
- No enrollment/waitlist data structures.
- No enrollment or drop service.
- No state mutation boundary.
- No concurrency mechanism.
- No test framework or test suite.
- No setup/run documentation.
- No AI usage record.
- No design specification.

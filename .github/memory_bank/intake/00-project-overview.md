# 00 - Project Overview

## CourseFlow

## Software Objective

Build a minimal, runnable course-registration service for one course offering. The system must support learner enrollment, course dropping, prerequisite eligibility validation, and FIFO waitlist management.

The implemented service:

- Enforce offering capacity without over-enrollment.
- Allow at most one active enrollment per learner at a time; a learner may apply again after a voluntary drop.
- Reject learners who do not satisfy the offering prerequisite rule.
- Treat an application as a request, distinct from an allocated enrollment.
- Register an eligible applicant on the waitlist once when no seat can be allocated.
- Prevent duplicate enrollment and duplicate waitlist entries.
- Remove an enrolled learner when that learner drops.
- Automatically promote eligible waitlisted learners in FIFO order when seats are available.
- Remove a waitlisted learner if they are found ineligible during promotion, then continue scanning in FIFO order.
- Give existing eligible waitlisted learners priority over new applicants; if no eligible waiter exists, allow a new eligible applicant to use a vacant seat.
- Preserve enrollment, capacity, waitlist, and prerequisite state across successful, failed, and invalid operations.
- Has focused automated tests for normal, duplicate, prerequisite, waitlist, drop, and the owner-selected concurrency safeguards.

The approved baseline is a Java 21-compatible service with a thin CLI demonstration interface, Maven Wrapper, JUnit 5, and an in-memory registration store. Course-specific offering configuration is loaded and validated from an external properties file at startup. State-changing service operations are synchronized within the process. The system remains independent of frontend, catalog, payment, identity, multi-term, deployment, HTTP, and database concerns.

## Source Requirements and Project-Owner Decisions

The assessment establishes the bounded one-offering workflow and exactly seven source acceptance criteria. The detailed lifecycle, active-only enrollment interpretation, ALL-prerequisite model, ineligible-waiter cancellation, existing-waiter priority, vacant-seat policy, and technical baseline are project-owner-approved assumptions or decisions, not additional source requirements. Their provenance is distinguished in `01-requirements-analysis.md` and `03-assumptions-and-decisions.md`.

## System Boundaries

The software covers one offering only. It does not implement a broader registration platform or configurable policy engine.

The data model and workflow are described in:

- `01-requirements-analysis.md` for system behavior and invariants.
- `02-repository-discovery.md` for repository facts.
- `03-assumptions-and-decisions.md` for approved business and technical decisions.
- `04-implementation-plan.md` for system architecture and implementation sequencing.
- `05-acceptance-test-matrix.md` for acceptance and edge-case verification.

## Approved Prerequisite and Waitlist Rules

The project owner has approved a minimal prerequisite model: the offering has a set of required prerequisite IDs, and a learner has a set of completed prerequisite IDs. A learner is eligible only when the learner has completed every required prerequisite.

Eligibility is checked on application and immediately before promotion. If a waitlisted learner is found ineligible, cancel and remove that waitlist registration, then continue through the queue. If the learner later becomes eligible, they must submit a fresh application and receive a new queue position.

Existing eligible waitlisted learners have priority over new applicants. The approved vacant-seat policy allows a new eligible applicant to take an available seat when no eligible waiter can be promoted; capacity is not reserved indefinitely for ineligible waitlist entries. See `03-assumptions-and-decisions.md` for the decision register and `04-implementation-plan.md` for operation ordering.

Course-specific offering identity, capacity, and required prerequisite IDs are maintained in an external Java properties file and loaded and validated at startup. The eligibility algorithm remains fixed: a learner must have completed every required prerequisite. Configuration is not reloaded while the process runs; restart to apply changes.

The registration service owns all business rules; the CLI only accepts input, invokes the service, and displays results and status. Java 21 is the minimum runtime and Maven compiler release target (`maven.compiler.release=21`); IntelliJ may continue using its configured JDK 23. Registration state is volatile in-memory data and is cleared on restart; offering configuration remains on disk.

## Project Scope and Delivery Requirements

The project delivery includes:

- Runnable scoped code.
- Focused automated tests.
- A proportionate design specification for service boundaries, data/API design, capacity invariants, waitlist rules, and concurrency or persistence.
- An AI-assisted engineering activity and verification log.
- Setup and run instructions.
- A concise limitations and follow-up risks summary.

The planning budget is 7-8 hours. The implementation should prioritize correctness, focused test coverage, maintainability, and independent verification over feature count.

Repository observations and approved technical decisions are tracked separately in `02-repository-discovery.md` and `03-assumptions-and-decisions.md`. The source requirements brief supplies the initial functional scope and must not be reinterpreted silently.

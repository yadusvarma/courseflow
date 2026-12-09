# CourseFlow — Engineering Memory Bank

## Purpose

This memory bank is the engineering knowledge base and source of truth for CourseFlow, a Course Registration and Waitlist Management System. It records the system requirements, repository findings, technical decisions, implementation plan, test strategy, risks, and AI-assisted engineering activities.

Any developer or AI agent joining the project should use this directory to understand the system, its constraints, approved decisions, and current delivery status.

## Project Purpose

The system is a minimal, reliable service for one course offering. It provides enrollment, course dropping, prerequisite eligibility validation, capacity management, duplicate prevention, and FIFO waitlist promotion.

The project requirements brief defines what the system must do. The memory bank records how the project team understands, designs, implements, tests, and maintains it.

## Documentation Structure

- `intake/00-project-overview.md` - project identity, scope, workflows, constraints, and delivery orientation.
- `intake/01-requirements-analysis.md` - functional and non-functional requirements, invariants, workflows, and traceability.
- `intake/02-repository-discovery.md` - confirmed repository facts, current environment, reusable components, and implementation gaps.
- `intake/03-assumptions-and-decisions.md` - approved business/technical decisions and their status.
- `intake/04-implementation-plan.md` - domain model, architecture, implementation phases, file plan, verification, and definition of done.
- `intake/05-acceptance-test-matrix.md` - project test specification and traceability.
- `intake/06-risks-and-open-questions.md` - engineering risk register and unresolved questions.
- `intake/07-ai-usage-record.md` - AI-Assisted Engineering Activity and Verification Log.

## Engineering Ownership

- Requirements are owned by the project requirements brief and refined through `01-requirements-analysis.md`.
- Repository observations are owned by `02-repository-discovery.md`.
- Approved decisions are owned by `03-assumptions-and-decisions.md`.
- Implementation sequencing is owned by `04-implementation-plan.md`.
- Software behavior verification is owned by `05-acceptance-test-matrix.md`.
- Delivery, maintainability, and AI-assisted engineering activity are governed by the principles below.

## Engineering Principles

1. Business correctness takes precedence over feature count.
2. Architecture remains proportionate to the actual requirements.
3. Existing project components and conventions are inspected before alternatives are introduced.
4. All state-changing operations preserve defined invariants.
5. Failed operations do not leave partially modified state.
6. Eligibility and waitlist behavior follow explicitly documented business rules.
7. Tests verify observable behavior and important edge cases.
8. AI-generated code and recommendations undergo independent engineering review.
9. Unnecessary infrastructure, dependencies, and abstractions are avoided.
10. Approved business and technical decisions are treated as authoritative; work remains within the approved implementation scope.

## Project Status

The planning-stage implementation gate was retained until the project owner explicitly authorized implementation on 2026-12-10. That gate has since been satisfied. The approved CourseFlow implementation is complete and has undergone final review. The recorded acceptance results show 27 passing tests with zero failures or errors; this records the implementation verification evidence, not an independently reproduced test run by each reader. The project is proceeding toward its feature-branch pull request and review.

The original planning gate remains part of the project history and does not imply that implementation is currently unauthorized. Scope and approved decisions remain governed by this memory bank.

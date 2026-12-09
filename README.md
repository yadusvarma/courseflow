# CourseFlow

CourseFlow is a minimal Java application for enrollment in one configured course offering. It validates prerequisites and capacity, maintains a FIFO waitlist, and promotes an eligible learner when an enrolled learner drops.

## Requirements

- JDK 21 or later.
- Maven Wrapper (included); the wrapper downloads the pinned Maven distribution on first use.

## Build and test

From the repository root, run:

```powershell
.\mvnw.cmd clean verify
```

Run only the automated tests with:

```powershell
.\mvnw.cmd test
```

Maven compiles against Java 21 using `maven.compiler.release=21`, even when run with a newer JDK.

## Run the CLI

```powershell
.\mvnw.cmd package
java -jar target\courseflow-1.0.0.jar
```

The CLI accepts `apply`, `drop`, `status`, and `exit`. For an application, enter the learner ID and comma-separated completed prerequisite IDs. Registration results and all state changes are handled by the registration service.

## Course configuration

The application loads `config/courseflow.properties` once during startup:

```properties
course.id=COURSE-101
course.capacity=3
course.required-prerequisites=JAVA-101,SQL-101
```

Course ID and positive capacity are required. The prerequisite property is also required, but may be explicitly empty for a course without prerequisites. IDs are trimmed; blank entries in a non-empty prerequisite list are rejected. To use another file, set the `courseflow.config` Java system property to its path, for example `java -Dcourseflow.config=C:\data\course.properties -jar target\courseflow-1.0.0.jar`.

## Example workflow

1. Run the application and enter `apply`.
2. Provide a learner ID and every configured prerequisite they have completed.
3. Use `status` to view enrollment and waitlist order.
4. Enter `drop` and an enrolled learner ID to release a seat and promote the earliest eligible waiter.
5. Enter `exit` to stop the application.

## Limitations

- Only one offering is supported.
- Enrollments and waitlist entries are held in memory and reset on process restart.
- The interface is CLI-only; there is no database, web API, authentication, or multi-process coordination.
- Configuration changes require restarting the application.
- The waitlist is managed only while the process is running; there is no background promotion scheduler.

Requirements, repository findings, approved decisions, and the acceptance matrix are maintained in [`.github/memory_bank/`](.github/memory_bank/README.md).

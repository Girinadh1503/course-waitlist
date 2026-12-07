# Course Waitlist Management System

**Developer:** Ram Girinadh Rayachoti  
**Language:** Java  
**Build Tool:** Apache Maven  
**Testing Framework:** JUnit 5  
**Code Coverage:** JaCoCo

## 1. Project Overview

I developed this Course Waitlist Management System to manage course registrations when enrollment capacity is limited.

The application allows learners to enroll in courses, validates prerequisites, manages waitlists and automatically promotes eligible learners when an enrolled learner drops a course.

I focused on implementing a simple, modular and concurrency-aware solution using Java collections and object-oriented design principles.

## 2. Key Features

- Course and learner management.
- Prerequisite validation.
- Course capacity management.
- Automatic waitlist registration.
- Duplicate enrollment prevention.
- Duplicate waitlist prevention.
- FIFO-based waitlist promotion.
- Automatic promotion after a course drop.
- Per-course concurrency protection.
- Automated unit testing.

## 3. Technology Stack

| Technology | Purpose |
|---|---|
| Java | Application development |
| Apache Maven | Build and dependency management |
| JUnit 5 | Automated testing |
| JaCoCo | Code coverage |
| ConcurrentHashMap | Concurrent map operations |
| ArrayDeque | FIFO waitlist management |
| ReentrantLock | Course-specific synchronization |
| AtomicLong | Waitlist sequence generation |

## 4. Project Structure

```text
course-waitlist/
│
├── docs/
│   ├── DESIGN_SPECIFICATION.md
│   └── AI_USAGE.md
│
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/
│   │           └── assessment/
│   │               ├── Main.java
│   │               └── course/
│   │                   ├── enums/
│   │                   ├── model/
│   │                   ├── repository/
│   │                   └── service/
│   │
│   └── test/
│       └── java/
│           └── com/
│               └── assessment/
│                   ├── MainTest.java
│                   └── course/
│                       ├── model/
│                       ├── repository/
│                       └── service/
│
├── pom.xml
└── README.md
```

## 5. Architecture

I organized the application into four primary components.

### Domain Model

I use the model classes to represent courses, learners, enrollments and waitlist entries.

### Repository

I implemented an in-memory repository to manage courses, learners, enrollment records and waitlist entries.

### Service

I implemented the enrollment service to handle business rules, prerequisite validation, capacity checks, dropping and automatic waitlist promotion.

### Application

I use Main.java as the application entry point to demonstrate the complete enrollment lifecycle.

For detailed architecture and design decisions, refer to:

`docs/DESIGN_SPECIFICATION.md`

## 6. Key Assumptions and Waitlist Policy

I implemented the assessment's bounded course-offering workflow using the permitted in-memory command-line fallback because no starter project or starter interfaces were provided to me.

My prerequisite and waitlist assumptions are:

- A learner is eligible only when their completed course IDs contain every prerequisite course ID required by the course.
- Only eligible learners can enroll or join a full course's waitlist.
- When a seat becomes available, I scan the waitlist in FIFO insertion order.
- I skip learners who are currently ineligible without removing their waitlist entries, then promote the earliest eligible learner.
- If no eligible learner is found, the seat remains vacant and skipped entries remain waiting.
- A waitlist entry whose learner record is missing is also skipped and retained; automatic orphan cleanup is not implemented.

This is a single in-memory course-registration slice, not a complete registration platform.

## 7. Prerequisites

Before running the application, I require:

- Java Development Kit compatible with the Java version configured in pom.xml.
- Apache Maven.
- IntelliJ IDEA or another Java IDE (optional).

I can verify the installed versions using:

```bash
java -version
javac -version
mvn -version
```

## 8. Build Instructions

I can clone the repository and navigate to the project directory:

```bash
git clone <repository-url>
cd course-waitlist
```

I compile the application using:

```bash
mvn clean compile
```

To execute the complete Maven verification lifecycle:

```bash
mvn clean verify
```

## 9. Running the Application

I can execute the application directly from IntelliJ by running Main.java.

Alternatively, from the project root:

```bash
mvn clean compile
java -cp target/classes com.assessment.Main
```

## 10. Sample Execution

I configured the demonstration with:

- Course: Advanced Java.
- Maximum capacity: 2.
- Learners: Ram, Raj and Arjun.
- Prerequisite: Core Java.

### Enrollment

```text
===== ENROLLMENT PROCESS =====

Ram -> ENROLLED
Raj -> ENROLLED
Arjun -> WAITLISTED
```

### Initial Course State

```text
Course: Advanced Java
Capacity: 2
Enrolled: 2
Available seats: 0

Enrolled learners:
- Ram
- Raj

Waitlisted learners:
- Arjun
```

### Drop and Automatic Promotion

```text
===== DROP PROCESS =====

Ram -> DROPPED
```

### Final Course State

```text
Course: Advanced Java
Capacity: 2
Enrolled: 2
Available seats: 0

Enrolled learners:
- Raj
- Arjun

Waitlisted learners:
No learners waiting.
```

This demonstrates that the earliest eligible waitlisted learner is automatically promoted when a seat becomes available.

## 11. Running Tests

I execute the automated test suite using:

```bash
mvn clean test
```

To generate the JaCoCo report:

```bash
mvn clean verify
```

I can view the generated report at:

```text
target/site/jacoco/index.html
```

The latest local `mvn clean verify` run completed successfully with 66 tests, zero failures, zero errors and zero skipped tests.

The latest JaCoCo coverage results are:

| Package | Instruction coverage | Branch coverage |
|---|---:|---:|
| `com.assessment` | 98% | 100% |
| `course.service` | 95% | 81% |
| `course.repository` | 99% | 93% |
| `course.model` | 100% | 100% |
| `course.enums` | 100% | N/A |
| **Overall** | **98%** | **90%** |

## 12. Design Considerations

I selected in-memory storage to keep the implementation simple and independently executable.

I keep the per-course `ReentrantLock` registry and `AtomicLong` waitlist sequence generator in `CourseRegistrationStore`. This means multiple `EnrollmentService` instances sharing the same store also share the same per-course locks.

I use `ArrayDeque` to maintain FIFO waitlist ordering. Since `ArrayDeque` is not thread-safe by itself, concurrent waitlist access must follow the repository's per-course locking contract.

I use `ConcurrentHashMap` for concurrent map operations. The locking strategy is limited to a shared store object within one JVM; it is not distributed locking.

## 13. Known Limitations

The current implementation has the following limitations:

- Application data is not persisted after termination.
- Synchronization is shared by service instances only when they use the same `CourseRegistrationStore` object.
- Separate repository objects and separate JVMs are not coordinated by the in-memory locks.
- Distributed locking is not implemented.
- Orphaned waitlist entries are skipped but not automatically removed.
- REST APIs and external integrations are not included.

I have documented potential improvements in the design specification.

## 14. Documentation

Additional project documentation:

- `docs/DESIGN_SPECIFICATION.md` – Architecture, business rules, data structures, concurrency and design decisions.
- `docs/AI_USAGE.md` – AI-assisted development activities, engineering decisions, verification process and engineering responsibility.

The latest verification results are local project results and should be regenerated with `mvn clean verify` after any code changes.

## 15. Conclusion

I implemented this application to demonstrate my understanding of Java collections, object-oriented design, concurrency, business logic implementation and automated testing.

I verified the application through Maven compilation, JUnit tests, JaCoCo coverage reports and a runnable end-to-end demonstration.

The implementation provides a foundation that can be extended with persistent storage, REST APIs and distributed synchronization for production environments.
# AI Usage and Engineering Verification

**Project:** Course Waitlist  
**Developer:** Ram Girinadh Rayachoti

## 1. Overview

During the development of my Course Waitlist application, I used AI as an engineering assistant to accelerate implementation, explore design alternatives, identify edge cases and improve test coverage.

I treated AI-generated suggestions as starting points rather than automatically accepting them.

I integrated the proposed solutions into my local project, reviewed the code, executed Maven commands, analyzed JaCoCo reports and verified the application's behavior.

## 2. Areas Where I Used AI Assistance

| Area | How I used AI |
|---|---|
| Project setup | I used AI assistance to configure my Maven project and organize packages. |
| Architecture | I explored layered architecture and separation of responsibilities. |
| Domain models | I generated initial implementations for Course, Learner, Enrollment and WaitlistEntry. |
| Repository | I evaluated Java collection choices for in-memory storage. |
| Business logic | I developed enrollment, dropping and FIFO promotion functionality with AI assistance. |
| Concurrency | I explored ConcurrentHashMap, AtomicLong and ReentrantLock. |
| Testing | I used AI to identify edge cases and prepare JUnit 5 test scenarios. |
| Code coverage | I reviewed JaCoCo reports and identified areas requiring additional tests. |
| Documentation | I used AI assistance to prepare the design specification and project documentation. |

## 3. AI-Assisted Engineering Activities

### 3.1 Architecture and Design

I used AI to explore an appropriate architecture for the application.

I adopted a layered structure consisting of:

- Domain model layer.
- Repository layer.
- Service layer.
- Application entry point.

I maintained these boundaries to keep the implementation modular and easier to test.

### 3.2 Data Structure Selection

I used AI assistance to understand and compare Java collections for the application.

I selected:

- ConcurrentHashMap for concurrent map access.
- Nested maps for course-specific enrollment storage.
- ArrayDeque for FIFO waitlist management.
- AtomicLong for sequence generation.
- ReentrantLock for course-specific synchronization.

I reviewed the tradeoffs associated with these choices before incorporating them into my implementation.

### 3.3 Business Logic Implementation

I used AI assistance while implementing:

- Enrollment validation.
- Prerequisite verification.
- Capacity checking.
- Duplicate prevention.
- Waitlist insertion.
- Course dropping.
- Automatic promotion of eligible learners.

I verified the resulting behavior through automated tests and a runnable demonstration.

### 3.4 Automated Testing

I used AI to identify important test scenarios and prepare initial JUnit 5 test implementations.

I covered:

- Successful enrollment.
- Full course capacity.
- Duplicate enrollment.
- Duplicate waitlist requests.
- FIFO promotion.
- Prerequisite failures.
- Invalid learner and course IDs.
- Invalid and repeated drops.
- Repository operations.
- Domain model validation.
- Defensive copying and immutability.
- Concurrent enrollment capacity protection across multiple service instances sharing the same repository.
- Concurrent course drops and waitlist promotion.
- Application entry-point demonstration through `Main.main()`.

### 3.5 Code Coverage Improvement

I executed JaCoCo reports to identify areas with incomplete test coverage.

Based on the reports, I added repository, domain model and service edge-case tests.

My latest reported coverage results were:

| Metric | Result |
|---|---:|
| Instruction coverage | 98% |
| Branch coverage | 90% |
| Model instruction coverage | 100% |
| Repository instruction coverage | 99% |
| Service instruction coverage | 95% |
| Application entry-point instruction coverage | 98% |

## 4. Representative AI Prompts

The following are representative summaries of the prompts I used during development, not verbatim transcripts.

1. Help me design a Java-based course waitlist application with separate model, repository and service layers.
2. Explain and implement an in-memory repository using appropriate Java collections.
3. Help me implement enrollment logic with prerequisite validation, capacity checking and waitlist management.
4. Explain how I can prevent race conditions during concurrent enrollment requests.
5. Implement FIFO waitlist promotion when an enrolled learner drops a course.
6. Generate JUnit 5 test scenarios for enrollment, dropping, duplicate requests and waitlist promotion.
7. Analyze my JaCoCo coverage report and suggest meaningful missing test cases.
8. Help me prepare a technical design specification for my implemented application.

## 5. Independent Verification

I independently executed the following commands in my local development environment:

### Compilation

```bash
mvn clean compile
```

I used this command to verify that the application compiled successfully.

### Automated testing

```bash
mvn clean test
```

I used this command to execute my JUnit tests and verify the expected business behavior.

### Full Maven verification

```bash
mvn clean verify
```

I used this command to execute the Maven verification lifecycle and generate my JaCoCo coverage report.

### Application demonstration

```bash
java -cp target/classes com.assessment.Main
```

I executed the application and verified the following workflow:

1. I created a course with a capacity of two learners.
2. I enrolled Ram successfully.
3. I enrolled Raj successfully.
4. I added Arjun to the waitlist because the course was full.
5. I dropped Ram from the course.
6. I verified that Arjun was automatically promoted.
7. I confirmed that the final enrollment count remained within course capacity.

## 6. Engineering Decisions and Limitations

During development, I identified several implementation tradeoffs.

I chose in-memory storage to avoid external infrastructure dependencies and keep the application easy to execute.

I initially explored keeping per-course ReentrantLock instances inside EnrollmentService. During review, I identified that two service instances sharing one repository would then have separate locks and could race while updating the same course.

I changed the design so CourseRegistrationStore owns the per-course lock registry and the AtomicLong waitlist sequence. EnrollmentService obtains the lock through the shared store before running the course-specific enrollment or drop workflow. This makes service instances that share the same CourseRegistrationStore use the same lock for a given course.

This is an in-process guarantee for service instances sharing the same store object. It does not provide coordination across separate repository objects, JVMs or distributed application instances.

I also recognized that ArrayDeque is not thread-safe independently. Waitlist access must follow the same per-course locking contract. Direct concurrent access that bypasses that contract is not made safe merely by using ConcurrentHashMap for the surrounding maps.

I retained in-memory storage for the assessment and documented the remaining limitations in my design specification.

## 7. Engineering Decisions: Accepted, Modified and Not Adopted

| AI-assisted suggestion or design area | My decision | Reason and verification |
|---|---|---|
| Separate model, repository, service and application layers | Accepted | Kept responsibilities separate and verified through compilation and layer-specific tests. |
| Use ConcurrentHashMap for shared map-backed data | Accepted | Used for courses, learners, enrollment maps and the course-lock registry; exercised through repository and concurrency tests. |
| Use ArrayDeque for FIFO waitlists | Accepted with a locking constraint | Preserved insertion order; ensured service workflows access each queue under the repository-owned course lock. |
| Use per-course ReentrantLock to protect enrollment and drop workflows | Modified | Moved lock ownership from EnrollmentService to CourseRegistrationStore after identifying that separate service instances would otherwise have independent locks. Added a two-service concurrent enrollment test using the same store. |
| Add test coverage for Main.java | Accepted | Added a test that runs Main.main(), captures console output and verifies enrollment, waitlisting, drop and promotion. |
| Exclude Main.java from JaCoCo to improve the percentage | Not adopted | Tested the application entry point instead of hiding it from the report. |
| Pursue 100% coverage regardless of value | Not adopted | Kept the remaining uncovered instructions/branches visible and prioritized meaningful business and concurrency scenarios. |

### 7.1 Files and decisions affected by AI-assisted work

The following table connects the main AI-assisted engineering activities to the project files I changed or reviewed. The prompt descriptions above are representative summaries rather than verbatim transcripts.

| AI-assisted activity | Files affected | My review and independent verification |
|---|---|---|
| Define the domain model and enrollment statuses | `Course.java`, `Learner.java`, `Enrollment.java`, `WaitlistEntry.java`, `EnrollmentStatus.java` | Reviewed the model responsibilities and validation behavior; verified with the domain model tests. |
| Implement in-memory storage and waitlist operations | `CourseRegistrationStore.java` | Reviewed the map and queue choices, duplicate handling and defensive-copy behavior; verified with repository tests. |
| Implement enrollment, drop and FIFO promotion | `EnrollmentService.java` | Reviewed prerequisite, capacity, duplicate and promotion rules; verified with service tests and the runnable demonstration. |
| Move per-course lock ownership to the shared repository | `CourseRegistrationStore.java`, `EnrollmentService.java` | Changed the initial service-owned lock design after identifying the separate-lock problem across service instances; verified with a concurrent test using two service instances sharing one store. |
| Add focused concurrency and edge-case tests | `EnrollmentServiceTest.java` | Added tests for concurrent enrollment, multiple service instances, concurrent drops, ineligible learners and missing learner records; verified through `mvn clean verify`. |
| Cover the application demonstration | `MainTest.java` | Added a test that invokes `Main.main()` and checks the enrollment, waitlist, drop and promotion output. |
| Document design, AI usage and execution | `README.md`, `docs/DESIGN_SPECIFICATION.md`, `docs/AI_USAGE.md` | Compared the documentation against the implemented behavior and the final local Maven/JaCoCo results. |

## 8. Verification Results

I independently ran the full Maven verification lifecycle after the final test additions:

```bash
mvn clean verify
```

The latest reported result was:

- **66 tests run**
- **0 failures**
- **0 errors**
- **0 skipped**
- **98% overall instruction coverage**
- **90% overall branch coverage**

The latest JaCoCo package results were:

| Package | Instruction coverage | Branch coverage |
|---|---:|---:|
| `com.assessment` | 98% | 100% |
| `com.assessment.course.service` | 95% | 81% |
| `com.assessment.course.repository` | 99% | 93% |
| `com.assessment.course.model` | 100% | 100% |
| `com.assessment.course.enums` | 100% | N/A |
| **Overall** | **98%** | **90%** |

I also reviewed the Surefire test summaries for the three course test classes: 20 model tests, 26 repository tests and 19 service tests. The additional application entry-point test brings the total to 66.

## 9. My Responsibility and Review Process

I used AI to assist with code generation, technical explanations, design exploration, test planning and documentation.

I integrated the suggested implementations into my local project and verified them through compilation, automated tests, coverage reports and application execution.

I reviewed the design decisions and identified limitations that need consideration before production deployment.

I take responsibility for the final implementation, engineering decisions, test results and submitted deliverables.

## 10. Conclusion

Using AI assistance helped me accelerate the development process and explore Java collections, concurrency, software architecture and automated testing.

I combined that assistance with local implementation, code review, automated verification and application execution.

My objective was to use AI as an engineering productivity tool while retaining responsibility for the quality, correctness and maintainability of the final solution.
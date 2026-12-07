# Course Waitlist – Design Specification

**Assessment:** AI-Assisted Engineering Assessment  
**Developer:** Ram Girinadh Rayachoti  
**Language:** Java  
**Build Tool:** Maven  
**Storage:** In-memory  
**Testing:** JUnit 5

---

## 1. Objective

I developed this application to implement a course registration and waitlist management system.

My objective was to support learner enrollment, prerequisite validation, course dropping and automatic FIFO waitlist promotion while maintaining course capacity and preventing duplicate registrations.

I focused on keeping the implementation simple, modular, testable and easy to extend.

## 2. Scope

I implemented the following functionality:

- Enrolling learners into courses.
- Validating course prerequisites.
- Checking course capacity before enrollment.
- Automatically adding eligible learners to a waitlist when a course is full.
- Preventing duplicate enrollment and waitlist entries.
- Allowing learners to drop courses.
- Automatically promoting the earliest eligible waitlisted learner.
- Protecting course enrollment operations against concurrent requests.

I intentionally used in-memory storage to keep the implementation self-contained and avoid external infrastructure dependencies.

No starter project or starter interfaces were provided to me. I therefore used the assessment's permitted minimal Java command-line and in-memory-store fallback, rather than replacing or extending an existing starter architecture.

The current implementation does not include authentication, frontend development, payment processing or persistent database storage.

## 3. Architecture and Design

I organized the application into separate layers to maintain separation of concerns.

### 3.1 Domain Model

I created the following domain classes:

**Course.java**

I use this class to represent a course. It contains:
- Course ID.
- Course name.
- Maximum enrollment capacity.
- Prerequisite course IDs.

**Learner.java**

I use this class to represent a learner. It contains:
- Learner ID.
- Learner name.
- Completed course IDs.

**Enrollment.java**

I use this class to represent a successful course registration and maintain the enrollment timestamp.

**WaitlistEntry.java**

I use this class to represent a learner waiting for an available seat. It maintains the learner ID, course ID, queue sequence number and joining timestamp.

### 3.2 Repository Layer

I implemented `CourseRegistrationStore.java` to manage in-memory application data.

It provides operations for:
- Adding and retrieving courses.
- Adding and retrieving learners.
- Creating and removing enrollments.
- Checking enrollment status.
- Managing waitlist entries.
- Retrieving enrollment and waitlist counts.

### 3.3 Service Layer

I implemented `EnrollmentService.java` to handle the core business logic.

It is responsible for:
- Validating enrollment requests.
- Checking prerequisites.
- Checking available capacity.
- Preventing duplicate registrations.
- Adding learners to the waitlist.
- Processing course drops.
- Promoting eligible waitlisted learners.

### 3.4 Application Entry Point

I implemented `Main.java` to demonstrate the complete enrollment lifecycle, including enrollment, waitlisting, dropping and automatic promotion.

## 4. Data Structures and Technology Choices

I selected Java collections based on the operations required by the application.

| Data | Collection | My reason for choosing it |
|---|---|---|
| Courses | ConcurrentHashMap | Fast lookup and concurrent map operations |
| Learners | ConcurrentHashMap | Fast learner lookup |
| Enrollments | Nested ConcurrentHashMap | Course-specific enrollment lookup and duplicate prevention |
| Waitlists | ArrayDeque | Efficient FIFO queue operations |
| Course locks | ConcurrentHashMap | Maintain a separate lock for each course |
| Sequence generation | AtomicLong | Generate unique sequence numbers safely |

I used a nested map for enrollments so that I can retrieve enrollment information for a particular course without scanning every enrollment record.

I chose ArrayDeque because it supports efficient insertion at the rear and preserves the order in which learners join the waitlist.

## 5. Business Rules and Assumptions

### 5.1 Enrollment Rules

I implemented the following rules:

1. The course and learner must exist.
2. A learner cannot enroll in the same course more than once.
3. An already enrolled learner cannot join the same course's waitlist.
4. A learner must satisfy all course prerequisites.
5. If capacity is available, I enroll the learner immediately.
6. If the course is full, I add the eligible learner to the waitlist.
7. I prevent duplicate waitlist entries.

### 5.2 Prerequisite Validation

I used Java's `Set.containsAll()` operation to validate prerequisites.

I consider a learner eligible when their completed course IDs contain all the prerequisite course IDs required by the selected course.

### 5.3 Waitlist Promotion Policy

I implemented FIFO promotion among eligible learners.

When an enrolled learner drops a course:

1. I retrieve the course's waitlist in insertion order.
2. I inspect each learner in that order.
3. I validate the learner's prerequisites.
4. I skip ineligible learners without removing their waitlist entries.
5. I promote the earliest eligible learner.
6. I remove the promoted learner from the waitlist.

If no eligible learner is available, I leave the seat vacant.

An orphaned waitlist entry, where the learner record no longer exists, is skipped but currently retained. Automatic cleanup is a potential future improvement.

## 6. Capacity and Data Consistency

I designed the application around the following invariants.

**Capacity invariant**

I ensure that:

Enrolled learner count must never exceed course capacity.

**Uniqueness invariant**

I prevent duplicate enrollment records for the same learner and course.

**Enrollment and waitlist exclusivity**

A learner should not simultaneously be enrolled and waitlisted for the same course.

**Eligibility invariant**

Only learners satisfying the prerequisite requirements can be enrolled or promoted.

**FIFO invariant**

I preserve waitlist insertion order when considering eligible learners for promotion.

## 7. Concurrency Strategy

I used `ConcurrentHashMap` for concurrent access to the application's map-based data structures.

However, I recognized that thread-safe map operations alone are insufficient to protect the complete enrollment workflow.

For example, two requests could simultaneously check the same available seat and both attempt to consume it.

To prevent this, I implemented per-course locking using `ReentrantLock`.

I maintain a separate lock for each course in `CourseRegistrationStore`, using a `ConcurrentHashMap<Long, ReentrantLock>` as the lock registry. `EnrollmentService` asks the shared store to execute each course-specific enrollment or drop workflow while holding that course's lock.

This ownership is important: multiple `EnrollmentService` instances that share the same `CourseRegistrationStore` also share its lock registry. Therefore, operations on the same course are serialized even when they are initiated through different service instances. Operations for different courses can proceed concurrently.

I also keep the `AtomicLong` waitlist sequence generator in `CourseRegistrationStore`, so service instances sharing the store use the same sequence source.

**Concurrency limitations:** This synchronization works only for service instances sharing the same `CourseRegistrationStore` object in one JVM. It does not coordinate separate repository objects or multiple application instances. `ArrayDeque` is not thread-safe by itself, so all concurrent access to a course's waitlist must follow the repository's per-course locking contract. The lock registry can also grow as new course IDs are encountered; lifecycle cleanup would be a future improvement.

## 8. Persistence Approach

I chose in-memory storage because I wanted to keep the assessment implementation simple and independently executable.

My repository uses ConcurrentHashMap and ArrayDeque to maintain application state.

Advantages:
- No external database setup.
- Fast execution.
- Simple local testing.
- Easy demonstration.

Limitations:
- Data is lost when the application terminates.
- No persistent transaction management.
- No coordination between multiple application instances.

For a production implementation, I would consider a relational database with transactional operations, unique constraints and appropriate locking mechanisms.

## 9. Testing Strategy

I implemented automated tests using JUnit 5.

I organized tests separately for the domain models, repository and service layers.

I covered the following scenarios:

- Successful enrollment.
- Full-capacity waitlisting.
- Duplicate enrollment.
- Duplicate waitlist requests.
- FIFO promotion.
- Prerequisite validation.
- Invalid learner and course IDs.
- Invalid and repeated drops.
- Ineligible learner skipping.
- Repository duplicate prevention.
- Defensive copying and immutable collections.
- Concurrent enrollment capacity protection using one service instance.
- Concurrent enrollment through two service instances sharing the same store.
- Concurrent drops with waitlist promotion.
- Application entry-point demonstration through `Main.main()`.

I used JaCoCo to measure code coverage and identify areas requiring additional testing.

### Latest reported JaCoCo results

| Metric | Coverage |
|---|---:|
| Overall instruction coverage | 98% |
| Overall branch coverage | 90% |
| Application entry-point instruction coverage | 98% |
| Service instruction coverage | 95% |
| Repository instruction coverage | 99% |
| Model instruction coverage | 100% |
| Enum instruction coverage | 100% |

These results are from my latest local `mvn clean verify` run. The complete test suite contains 66 tests: 20 model tests, 26 repository tests, 19 service tests and 1 application entry-point test. All 66 passed with zero failures, errors or skipped tests.

## 10. Limitations and Future Improvements

I identified the following areas for future improvement:

1. Replace in-memory storage with a persistent database.
2. Introduce database-level uniqueness constraints.
3. Implement transaction-based synchronization for multi-instance deployments.
4. Add automatic cleanup for orphaned waitlist entries.
5. Introduce REST APIs for external integrations if required.
6. Add structured logging and monitoring.
7. Define a policy for prerequisite changes while a learner is already waitlisted.
8. Improve lifecycle management of course locks for dynamically created courses.
9. Expand concurrency testing to cover mixed enrollment/drop operations and additional contention patterns.

## 11. Conclusion

I designed and implemented the Course Waitlist application with a focus on correctness, maintainability and concurrency safety.

I separated the domain models, repository and service responsibilities to keep the business logic understandable and testable.

I verified the implementation through Maven compilation, 66 automated JUnit tests, JaCoCo coverage reports and a runnable application demonstration. The latest report shows 98% instruction coverage and 90% branch coverage.

The current implementation provides the core course enrollment, dropping and FIFO waitlist-promotion functionality while documenting its assumptions and limitations.

package com.assessment.course.model;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DomainModelTest {

    // ---------------- COURSE TESTS ----------------

    @Test
    void shouldCreateCourseSuccessfully() {

        Course course = new Course(
                201L,
                "Advanced Java",
                3,
                Set.of(101L, 102L)
        );

        assertEquals(201L, course.getId());
        assertEquals("Advanced Java", course.getName());
        assertEquals(3, course.getCapacity());
        assertEquals(Set.of(101L, 102L),
                course.getPrerequisiteCourseIds());
    }

    @Test
    void shouldRejectNullCourseId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Course(null, "Java", 3, Set.of())
        );
    }

    @Test
    void shouldRejectZeroCourseId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Course(0L, "Java", 3, Set.of())
        );
    }

    @Test
    void shouldRejectNegativeCourseId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Course(-1L, "Java", 3, Set.of())
        );
    }

    @Test
    void shouldRejectNullCourseName() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Course(201L, null, 3, Set.of())
        );
    }

    @Test
    void shouldRejectBlankCourseName() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Course(201L, "   ", 3, Set.of())
        );
    }

    @Test
    void shouldRejectZeroCapacity() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Course(201L, "Java", 0, Set.of())
        );
    }

    @Test
    void shouldRejectNegativeCapacity() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Course(201L, "Java", -1, Set.of())
        );
    }

    @Test
    void shouldRejectNullPrerequisiteSet() {

        assertThrows(
                NullPointerException.class,
                () -> new Course(201L, "Java", 3, null)
        );
    }

    @Test
    void shouldNotAllowExternalModificationOfPrerequisites() {

        Set<Long> prerequisites = new HashSet<>();
        prerequisites.add(101L);

        Course course = new Course(
                201L,
                "Advanced Java",
                3,
                prerequisites
        );

        prerequisites.add(102L);

        assertEquals(
                Set.of(101L),
                course.getPrerequisiteCourseIds()
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> course.getPrerequisiteCourseIds().add(103L)
        );
    }

    // ---------------- LEARNER TESTS ----------------

    @Test
    void shouldCreateLearnerSuccessfully() {

        Learner learner = new Learner(
                1L,
                "Ram",
                Set.of(101L, 102L)
        );

        assertEquals(1L, learner.getId());
        assertEquals("Ram", learner.getName());

        assertEquals(
                Set.of(101L, 102L),
                learner.getCompletedCourseIds()
        );
    }

    @Test
    void shouldRejectNullLearnerId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Learner(null, "Ram", Set.of())
        );
    }

    @Test
    void shouldRejectZeroLearnerId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Learner(0L, "Ram", Set.of())
        );
    }

    @Test
    void shouldRejectNegativeLearnerId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Learner(-1L, "Ram", Set.of())
        );
    }

    @Test
    void shouldRejectNullLearnerName() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Learner(1L, null, Set.of())
        );
    }

    @Test
    void shouldRejectBlankLearnerName() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Learner(1L, "   ", Set.of())
        );
    }

    @Test
    void shouldRejectNullCompletedCourseSet() {

        assertThrows(
                NullPointerException.class,
                () -> new Learner(1L, "Ram", null)
        );
    }

    @Test
    void shouldNotAllowExternalModificationOfCompletedCourses() {

        Set<Long> completedCourses = new HashSet<>();
        completedCourses.add(101L);

        Learner learner = new Learner(
                1L,
                "Ram",
                completedCourses
        );

        completedCourses.add(102L);

        assertEquals(
                Set.of(101L),
                learner.getCompletedCourseIds()
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> learner.getCompletedCourseIds().add(103L)
        );
    }

    // ---------------- ENROLLMENT TESTS ----------------

    @Test
    void shouldCreateEnrollmentSuccessfully() {

        Enrollment enrollment =
                new Enrollment(1L, 201L);

        assertEquals(1L, enrollment.getLearnerId());
        assertEquals(201L, enrollment.getCourseId());
        assertNotNull(enrollment.getEnrolledAt());
    }

    // ---------------- WAITLIST TESTS ----------------

    @Test
    void shouldCreateWaitlistEntrySuccessfully() {

        WaitlistEntry entry =
                new WaitlistEntry(1L, 201L, 100L);

        assertEquals(1L, entry.getLearnerId());
        assertEquals(201L, entry.getCourseId());
        assertEquals(100L, entry.getSequenceNumber());
        assertNotNull(entry.getJoinedAt());
    }
}

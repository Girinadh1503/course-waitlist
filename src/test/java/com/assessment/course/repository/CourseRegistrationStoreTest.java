
package com.assessment.course.repository;

import com.assessment.course.model.Course;
import com.assessment.course.model.Learner;
import com.assessment.course.model.Enrollment;
import com.assessment.course.model.WaitlistEntry;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CourseRegistrationStoreTest {

    private CourseRegistrationStore store;

    private static final Long COURSE_ID = 201L;
    private static final Long LEARNER_ID = 1L;

    @BeforeEach
    void setUp() {
        store = new CourseRegistrationStore();

        store.addCourse(new Course(
                COURSE_ID,
                "Advanced Java",
                3,
                Set.of(101L)
        ));

        store.addLearner(new Learner(
                LEARNER_ID,
                "Ram",
                Set.of(101L)
        ));
    }

    // 1. Add and retrieve course

    @Test
    void shouldAddAndRetrieveCourse() {

        Course course = store.findCourse(COURSE_ID)
                .orElseThrow();

        assertEquals(COURSE_ID, course.getId());
        assertEquals("Advanced Java", course.getName());
    }

    // 2. Reject duplicate course

    @Test
    void shouldRejectDuplicateCourse() {

        Course duplicate = new Course(
                COURSE_ID,
                "Advanced Java Updated",
                5,
                Set.of()
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> store.addCourse(duplicate)
        );
    }

    // 3. Find nonexistent course

    @Test
    void shouldReturnEmptyForUnknownCourse() {

        assertTrue(store.findCourse(999L).isEmpty());
    }

    // 4. Reject null course

    @Test
    void shouldRejectNullCourse() {

        assertThrows(
                NullPointerException.class,
                () -> store.addCourse(null)
        );
    }

    // 5. Add and retrieve learner

    @Test
    void shouldAddAndRetrieveLearner() {

        Learner learner = store.findLearner(LEARNER_ID)
                .orElseThrow();

        assertEquals(LEARNER_ID, learner.getId());
        assertEquals("Ram", learner.getName());
    }

    // 6. Reject duplicate learner

    @Test
    void shouldRejectDuplicateLearner() {

        Learner duplicate = new Learner(
                LEARNER_ID,
                "Ram Updated",
                Set.of()
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> store.addLearner(duplicate)
        );
    }

    // 7. Find nonexistent learner

    @Test
    void shouldReturnEmptyForUnknownLearner() {

        assertTrue(store.findLearner(999L).isEmpty());
    }

    // 8. Reject null learner

    @Test
    void shouldRejectNullLearner() {

        assertThrows(
                NullPointerException.class,
                () -> store.addLearner(null)
        );
    }

    // 9. Add enrollment

    @Test
    void shouldAddEnrollmentSuccessfully() {

        Enrollment enrollment =
                new Enrollment(LEARNER_ID, COURSE_ID);

        boolean result = store.addEnrollment(enrollment);

        assertTrue(result);

        assertTrue(store.isEnrolled(
                COURSE_ID, LEARNER_ID
        ));

        assertEquals(1, store.getEnrolledCount(COURSE_ID));
    }

    // 10. Prevent duplicate enrollment

    @Test
    void shouldPreventDuplicateEnrollment() {

        Enrollment first =
                new Enrollment(LEARNER_ID, COURSE_ID);

        Enrollment second =
                new Enrollment(LEARNER_ID, COURSE_ID);

        assertTrue(store.addEnrollment(first));
        assertFalse(store.addEnrollment(second));

        assertEquals(1, store.getEnrolledCount(COURSE_ID));
    }

    // 11. Enrollment for unknown course

    @Test
    void shouldRejectEnrollmentForUnknownCourse() {

        Enrollment enrollment =
                new Enrollment(LEARNER_ID, 999L);

        assertFalse(store.addEnrollment(enrollment));
    }

    // 12. Check nonexistent enrollment

    @Test
    void shouldReturnFalseWhenLearnerIsNotEnrolled() {

        assertFalse(store.isEnrolled(COURSE_ID, 999L));
    }

    // 13. Remove enrollment

    @Test
    void shouldRemoveEnrollmentSuccessfully() {

        store.addEnrollment(
                new Enrollment(LEARNER_ID, COURSE_ID)
        );

        var removed = store.removeEnrollment(
                COURSE_ID, LEARNER_ID
        );

        assertTrue(removed.isPresent());

        assertFalse(store.isEnrolled(
                COURSE_ID, LEARNER_ID
        ));

        assertEquals(0, store.getEnrolledCount(COURSE_ID));
    }

    // 14. Remove nonexistent enrollment

    @Test
    void shouldReturnEmptyWhenRemovingUnknownEnrollment() {

        assertTrue(
                store.removeEnrollment(
                        COURSE_ID, 999L
                ).isEmpty()
        );
    }

    // 15. Get count for unknown course

    @Test
    void shouldReturnZeroForUnknownCourseEnrollmentCount() {

        assertEquals(0, store.getEnrolledCount(999L));
    }

    // 16. Add waitlist entry

    @Test
    void shouldAddWaitlistEntrySuccessfully() {

        WaitlistEntry entry =
                new WaitlistEntry(LEARNER_ID, COURSE_ID, 1L);

        assertTrue(store.addWaitlistEntry(entry));

        assertTrue(store.isWaitlisted(
                COURSE_ID, LEARNER_ID
        ));

        assertEquals(1, store.getWaitlistSize(COURSE_ID));
    }

    // 17. Prevent duplicate waitlist entry

    @Test
    void shouldPreventDuplicateWaitlistEntry() {

        WaitlistEntry first =
                new WaitlistEntry(LEARNER_ID, COURSE_ID, 1L);

        WaitlistEntry second =
                new WaitlistEntry(LEARNER_ID, COURSE_ID, 2L);

        assertTrue(store.addWaitlistEntry(first));
        assertFalse(store.addWaitlistEntry(second));

        assertEquals(1, store.getWaitlistSize(COURSE_ID));
    }

    // 18. Add waitlist entry for unknown course

    @Test
    void shouldRejectWaitlistEntryForUnknownCourse() {

        WaitlistEntry entry =
                new WaitlistEntry(LEARNER_ID, 999L, 1L);

        assertFalse(store.addWaitlistEntry(entry));
    }

    // 19. Get empty waitlist

    @Test
    void shouldReturnEmptyWaitlistForUnknownCourse() {

        assertTrue(store.getWaitlistEntries(999L).isEmpty());
    }

    // 20. Get waitlist size for unknown course

    @Test
    void shouldReturnZeroForUnknownWaitlist() {

        assertEquals(0, store.getWaitlistSize(999L));
    }

    // 21. Verify FIFO ordering

    @Test
    void shouldMaintainWaitlistInsertionOrder() {

        store.addWaitlistEntry(
                new WaitlistEntry(1L, COURSE_ID, 1L)
        );

        store.addWaitlistEntry(
                new WaitlistEntry(2L, COURSE_ID, 2L)
        );

        store.addWaitlistEntry(
                new WaitlistEntry(3L, COURSE_ID, 3L)
        );

        List<WaitlistEntry> entries =
                store.getWaitlistEntries(COURSE_ID);

        assertEquals(3, entries.size());

        assertEquals(1L, entries.get(0).getLearnerId());
        assertEquals(2L, entries.get(1).getLearnerId());
        assertEquals(3L, entries.get(2).getLearnerId());
    }

    // 22. Returned waitlist must not be modifiable

    @Test
    void shouldReturnUnmodifiableWaitlistSnapshot() {

        store.addWaitlistEntry(
                new WaitlistEntry(LEARNER_ID, COURSE_ID, 1L)
        );

        List<WaitlistEntry> entries =
                store.getWaitlistEntries(COURSE_ID);

        assertThrows(
                UnsupportedOperationException.class,
                entries::clear
        );

        assertEquals(1, store.getWaitlistSize(COURSE_ID));
    }

    // 23. Remove waitlist entry

    @Test
    void shouldRemoveWaitlistEntrySuccessfully() {

        store.addWaitlistEntry(
                new WaitlistEntry(LEARNER_ID, COURSE_ID, 1L)
        );

        boolean removed = store.removeWaitlistEntry(
                COURSE_ID, LEARNER_ID
        );

        assertTrue(removed);

        assertFalse(store.isWaitlisted(
                COURSE_ID, LEARNER_ID
        ));

        assertEquals(0, store.getWaitlistSize(COURSE_ID));
    }

    // 24. Remove nonexistent waitlist entry

    @Test
    void shouldReturnFalseWhenRemovingUnknownWaitlistEntry() {

        assertFalse(
                store.removeWaitlistEntry(
                        COURSE_ID, 999L
                )
        );
    }

    // 25. Remove waitlist entry from unknown course

    @Test
    void shouldReturnFalseWhenRemovingFromUnknownCourse() {

        assertFalse(
                store.removeWaitlistEntry(
                        999L, LEARNER_ID
                )
        );
    }

    // 26. Check waitlist for unknown course

    @Test
    void shouldReturnFalseWhenCheckingUnknownWaitlist() {

        assertFalse(store.isWaitlisted(999L, LEARNER_ID));
    }
}


package com.assessment.course.service;

import com.assessment.course.enums.EnrollmentStatus;
import com.assessment.course.model.Course;
import com.assessment.course.model.Learner;
import com.assessment.course.model.WaitlistEntry;
import com.assessment.course.repository.CourseRegistrationStore;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;

class EnrollmentServiceTest {

    private CourseRegistrationStore store;
    private EnrollmentService service;

    private static final Long COURSE_ID = 201L;
    private static final Long PREREQUISITE_ID = 101L;

    @BeforeEach
    void setUp() {

        store = new CourseRegistrationStore();
        service = new EnrollmentService(store);

        Course course = new Course(
                COURSE_ID,
                "Advanced Java",
                2,
                Set.of(PREREQUISITE_ID)
        );

        store.addCourse(course);
    }

    private Learner createEligibleLearner(Long id) {

        Learner learner = new Learner(
                id,
                "Learner-" + id,
                Set.of(PREREQUISITE_ID)
        );

        store.addLearner(learner);

        return learner;
    }

    private Learner createIneligibleLearner(Long id) {

        Learner learner = new Learner(
                id,
                "Learner-" + id,
                Set.of()
        );

        store.addLearner(learner);

        return learner;
    }

    // 1. Enrollment when capacity is available

    @Test
    void shouldEnrollLearnerWhenCapacityIsAvailable() {

        createEligibleLearner(1L);

        EnrollmentStatus result =
                service.enroll(1L, COURSE_ID);

        assertEquals(EnrollmentStatus.ENROLLED, result);

        assertTrue(store.isEnrolled(COURSE_ID, 1L));

        assertEquals(1, store.getEnrolledCount(COURSE_ID));
    }

    // 2. Add learner to waitlist when course is full

    @Test
    void shouldAddLearnerToWaitlistWhenCourseIsFull() {

        createEligibleLearner(1L);
        createEligibleLearner(2L);
        createEligibleLearner(3L);

        service.enroll(1L, COURSE_ID);
        service.enroll(2L, COURSE_ID);

        EnrollmentStatus result =
                service.enroll(3L, COURSE_ID);

        assertEquals(EnrollmentStatus.WAITLISTED, result);

        assertTrue(store.isWaitlisted(COURSE_ID, 3L));

        assertEquals(2, store.getEnrolledCount(COURSE_ID));
        assertEquals(1, store.getWaitlistSize(COURSE_ID));
    }

    // 3. Prevent duplicate enrollment

    @Test
    void shouldNotAllowDuplicateEnrollment() {

        createEligibleLearner(1L);

        service.enroll(1L, COURSE_ID);

        EnrollmentStatus result =
                service.enroll(1L, COURSE_ID);

        assertEquals(
                EnrollmentStatus.ALREADY_ENROLLED,
                result
        );

        assertEquals(1, store.getEnrolledCount(COURSE_ID));
    }

    // 4. Prevent duplicate waitlist entries

    @Test
    void shouldNotAllowDuplicateWaitlistEntries() {

        createEligibleLearner(1L);
        createEligibleLearner(2L);
        createEligibleLearner(3L);

        service.enroll(1L, COURSE_ID);
        service.enroll(2L, COURSE_ID);

        service.enroll(3L, COURSE_ID);

        EnrollmentStatus result =
                service.enroll(3L, COURSE_ID);

        assertEquals(
                EnrollmentStatus.ALREADY_WAITLISTED,
                result
        );

        assertEquals(1, store.getWaitlistSize(COURSE_ID));
    }

    // 5. Promote earliest eligible learner (FIFO)

    @Test
    void shouldPromoteFirstWaitlistedLearnerWhenStudentDrops() {

        for (long id = 1; id <= 4; id++) {
            createEligibleLearner(id);
        }

        service.enroll(1L, COURSE_ID);
        service.enroll(2L, COURSE_ID);
        service.enroll(3L, COURSE_ID);
        service.enroll(4L, COURSE_ID);

        EnrollmentStatus result =
                service.drop(1L, COURSE_ID);

        assertEquals(EnrollmentStatus.DROPPED, result);

        assertFalse(store.isEnrolled(COURSE_ID, 1L));

        assertTrue(store.isEnrolled(COURSE_ID, 3L));

        assertFalse(store.isEnrolled(COURSE_ID, 4L));

        assertEquals(2, store.getEnrolledCount(COURSE_ID));
        assertEquals(1, store.getWaitlistSize(COURSE_ID));
    }

    // 6. Reject learner who doesn't satisfy prerequisites

    @Test
    void shouldRejectLearnerWhoHasNotCompletedPrerequisites() {

        createIneligibleLearner(1L);

        EnrollmentStatus result =
                service.enroll(1L, COURSE_ID);

        assertEquals(
                EnrollmentStatus.PREREQUISITE_NOT_MET,
                result
        );

        assertFalse(store.isEnrolled(COURSE_ID, 1L));
        assertFalse(store.isWaitlisted(COURSE_ID, 1L));
    }

    // 7. Reject invalid learner and course

    @Test
    void shouldReturnInvalidLearnerForUnknownLearner() {

        EnrollmentStatus result =
                service.enroll(999L, COURSE_ID);

        assertEquals(
                EnrollmentStatus.INVALID_LEARNER,
                result
        );
    }

    @Test
    void shouldReturnInvalidCourseForUnknownCourse() {

        createEligibleLearner(1L);

        EnrollmentStatus result =
                service.enroll(1L, 999L);

        assertEquals(
                EnrollmentStatus.INVALID_COURSE,
                result
        );
    }

    // 8. Reject dropping a learner who isn't enrolled

    @Test
    void shouldRejectDropWhenLearnerIsNotEnrolled() {

        createEligibleLearner(1L);

        EnrollmentStatus result =
                service.drop(1L, COURSE_ID);

        assertEquals(
                EnrollmentStatus.NOT_ENROLLED,
                result
        );

        assertEquals(0, store.getEnrolledCount(COURSE_ID));
    }

    // 9. Prevent repeated drops

    @Test
    void shouldRejectRepeatedDrop() {

        createEligibleLearner(1L);

        service.enroll(1L, COURSE_ID);

        EnrollmentStatus firstDrop =
                service.drop(1L, COURSE_ID);

        EnrollmentStatus secondDrop =
                service.drop(1L, COURSE_ID);

        assertEquals(EnrollmentStatus.DROPPED, firstDrop);

        assertEquals(
                EnrollmentStatus.NOT_ENROLLED,
                secondDrop
        );

        assertEquals(0, store.getEnrolledCount(COURSE_ID));
    }

    // 10. Skip ineligible learner but retain their waitlist position

    @Test
    void shouldSkipIneligibleLearnerAndRetainTheirWaitlistEntry() {

        createEligibleLearner(1L);
        createEligibleLearner(2L);
        createIneligibleLearner(3L);
        createEligibleLearner(4L);

        service.enroll(1L, COURSE_ID);
        service.enroll(2L, COURSE_ID);

        // Simulate an existing waitlist containing a learner
        // whose eligibility is no longer valid.
        store.addWaitlistEntry(
                new WaitlistEntry(3L, COURSE_ID, 1L)
        );

        store.addWaitlistEntry(
                new WaitlistEntry(4L, COURSE_ID, 2L)
        );

        service.drop(1L, COURSE_ID);

        assertTrue(store.isEnrolled(COURSE_ID, 4L));

        assertFalse(store.isEnrolled(COURSE_ID, 3L));

        assertTrue(store.isWaitlisted(COURSE_ID, 3L));

        assertFalse(store.isWaitlisted(COURSE_ID, 4L));

        assertEquals(1, store.getWaitlistSize(COURSE_ID));
    }

    // 11. Concurrent enrollment must never exceed capacity

    @Test
    void shouldNeverExceedCapacityDuringConcurrentEnrollment()
            throws Exception {

        int totalLearners = 50;

        for (long id = 1; id <= totalLearners; id++) {
            createEligibleLearner(id);
        }

        ExecutorService executor =
                Executors.newFixedThreadPool(10);

        CountDownLatch startSignal = new CountDownLatch(1);

        try {

            List<Future<EnrollmentStatus>> futures =
                    new ArrayList<>();

            for (long id = 1; id <= totalLearners; id++) {

                final long learnerId = id;

                futures.add(executor.submit(() -> {

                    startSignal.await();

                    return service.enroll(
                            learnerId,
                            COURSE_ID
                    );
                }));
            }

            // Release all requests together
            startSignal.countDown();

            for (Future<EnrollmentStatus> future : futures) {
                EnrollmentStatus result = future.get();

                assertTrue(
                        result == EnrollmentStatus.ENROLLED
                                || result == EnrollmentStatus.WAITLISTED
                );
            }

            assertEquals(
                    2,
                    store.getEnrolledCount(COURSE_ID)
            );

            assertEquals(
                    48,
                    store.getWaitlistSize(COURSE_ID)
            );

        } finally {
            executor.shutdownNow();
        }
    }


    @Test
    void shouldRejectDropForUnknownCourse() {

        createEligibleLearner(1L);

        EnrollmentStatus result = service.drop(1L, 999L);

        assertEquals(EnrollmentStatus.INVALID_COURSE, result);
    }

    @Test
    void shouldRejectDropForUnknownLearner() {

        EnrollmentStatus result = service.drop(999L, COURSE_ID);

        assertEquals(EnrollmentStatus.INVALID_LEARNER, result);
    }

    @Test
    void shouldDropSuccessfullyWhenWaitlistIsEmpty() {

        createEligibleLearner(1L);

        service.enroll(1L, COURSE_ID);

        EnrollmentStatus result = service.drop(1L, COURSE_ID);

        assertEquals(EnrollmentStatus.DROPPED, result);
        assertEquals(0, store.getEnrolledCount(COURSE_ID));
        assertEquals(0, store.getWaitlistSize(COURSE_ID));
    }

    @Test
    void shouldLeaveSeatVacantWhenAllWaitlistedLearnersAreIneligible() {

        createEligibleLearner(1L);
        createEligibleLearner(2L);
        createIneligibleLearner(3L);
        createIneligibleLearner(4L);

        service.enroll(1L, COURSE_ID);
        service.enroll(2L, COURSE_ID);

        // Seed existing waitlist entries.
        store.addWaitlistEntry(
                new WaitlistEntry(3L, COURSE_ID, 1L)
        );

        store.addWaitlistEntry(
                new WaitlistEntry(4L, COURSE_ID, 2L)
        );

        service.drop(1L, COURSE_ID);

        assertEquals(1, store.getEnrolledCount(COURSE_ID));

        assertTrue(store.isWaitlisted(COURSE_ID, 3L));
        assertTrue(store.isWaitlisted(COURSE_ID, 4L));

        assertFalse(store.isEnrolled(COURSE_ID, 3L));
        assertFalse(store.isEnrolled(COURSE_ID, 4L));
    }

    @Test
    void shouldSkipMissingLearnerRecordDuringPromotion() {

        createEligibleLearner(1L);
        createEligibleLearner(2L);
        createEligibleLearner(3L);

        service.enroll(1L, COURSE_ID);
        service.enroll(2L, COURSE_ID);

        // An orphaned waitlist entry.
        store.addWaitlistEntry(
                new WaitlistEntry(999L, COURSE_ID, 1L)
        );

        store.addWaitlistEntry(
                new WaitlistEntry(3L, COURSE_ID, 2L)
        );

        service.drop(1L, COURSE_ID);

        assertTrue(store.isEnrolled(COURSE_ID, 3L));
        assertTrue(store.isWaitlisted(COURSE_ID, 999L));
        assertEquals(1, store.getWaitlistSize(COURSE_ID));
    }


    @Test
    void shouldNeverExceedCapacityWhenTwoServiceInstancesEnrollConcurrently()
            throws Exception {

        int totalLearners = 50;

        // Create 50 eligible learners
        for (long id = 1; id <= totalLearners; id++) {
            createEligibleLearner(id);
        }

        // Both services share the SAME repository
        EnrollmentService serviceA = new EnrollmentService(store);
        EnrollmentService serviceB = new EnrollmentService(store);

        ExecutorService executor = Executors.newFixedThreadPool(10);

        CountDownLatch startSignal = new CountDownLatch(1);

        try {
            List<Future<EnrollmentStatus>> futures = new ArrayList<>();

            for (long id = 1; id <= totalLearners; id++) {

                final long learnerId = id;

                // Alternate requests between two service instances
                EnrollmentService selectedService =
                        learnerId % 2 == 0 ? serviceA : serviceB;

                futures.add(executor.submit(() -> {

                    startSignal.await();

                    return selectedService.enroll(
                            learnerId,
                            COURSE_ID
                    );
                }));
            }

            // Release all requests together
            startSignal.countDown();

            int enrolled = 0;
            int waitlisted = 0;

            for (Future<EnrollmentStatus> future : futures) {

                EnrollmentStatus result = future.get();

                if (result == EnrollmentStatus.ENROLLED) {
                    enrolled++;
                } else if (result == EnrollmentStatus.WAITLISTED) {
                    waitlisted++;
                } else {
                    fail("Unexpected enrollment status: " + result);
                }
            }

            // Verify business invariants
            assertEquals(2, enrolled);
            assertEquals(48, waitlisted);

            assertEquals(2, store.getEnrolledCount(COURSE_ID));
            assertEquals(48, store.getWaitlistSize(COURSE_ID));

            // No learner should be both enrolled and waitlisted
            for (long id = 1; id <= totalLearners; id++) {

                assertFalse(
                        store.isEnrolled(COURSE_ID, id)
                                && store.isWaitlisted(COURSE_ID, id),
                        "Learner " + id + " cannot be both enrolled and waitlisted"
                );
            }

        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void shouldPromoteWaitlistedLearnersDuringConcurrentDrops()
            throws Exception {

        createEligibleLearner(1L);
        createEligibleLearner(2L);
        createEligibleLearner(3L);
        createEligibleLearner(4L);

        // Fill course capacity
        service.enroll(1L, COURSE_ID);
        service.enroll(2L, COURSE_ID);

        // Add two learners to waitlist
        service.enroll(3L, COURSE_ID);
        service.enroll(4L, COURSE_ID);

        ExecutorService executor =
                Executors.newFixedThreadPool(2);

        CountDownLatch startSignal = new CountDownLatch(1);

        try {

            Future<EnrollmentStatus> firstDrop =
                    executor.submit(() -> {
                        startSignal.await();
                        return service.drop(1L, COURSE_ID);
                    });

            Future<EnrollmentStatus> secondDrop =
                    executor.submit(() -> {
                        startSignal.await();
                        return service.drop(2L, COURSE_ID);
                    });

            // Start both drops together
            startSignal.countDown();

            assertEquals(
                    EnrollmentStatus.DROPPED,
                    firstDrop.get()
            );

            assertEquals(
                    EnrollmentStatus.DROPPED,
                    secondDrop.get()
            );

            // Verify final state
            assertEquals(2, store.getEnrolledCount(COURSE_ID));

            assertTrue(store.isEnrolled(COURSE_ID, 3L));
            assertTrue(store.isEnrolled(COURSE_ID, 4L));

            assertEquals(0, store.getWaitlistSize(COURSE_ID));

            assertFalse(store.isEnrolled(COURSE_ID, 1L));
            assertFalse(store.isEnrolled(COURSE_ID, 2L));

        } finally {
            executor.shutdownNow();
        }
    }
}

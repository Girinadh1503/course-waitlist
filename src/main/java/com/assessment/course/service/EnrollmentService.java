
package com.assessment.course.service;

import com.assessment.course.enums.EnrollmentStatus;
import com.assessment.course.model.Course;
import com.assessment.course.model.Learner;
import com.assessment.course.model.Enrollment;
import com.assessment.course.model.WaitlistEntry;
import com.assessment.course.repository.CourseRegistrationStore;

import java.util.List;
import java.util.Objects;

public class EnrollmentService {

    private final CourseRegistrationStore store;

    public EnrollmentService(CourseRegistrationStore store) {
        this.store = Objects.requireNonNull(store);
    }

    // ------------------------------------------------
    // ENROLL LEARNER
    // ------------------------------------------------

    public EnrollmentStatus enroll(Long learnerId, Long courseId) {

        if (courseId == null) {
            return EnrollmentStatus.INVALID_COURSE;
        }

        if (learnerId == null) {
            return EnrollmentStatus.INVALID_LEARNER;
        }

        return store.withCourseLock(courseId, () -> {

            Course course = store.findCourse(courseId).orElse(null);

            if (course == null) {
                return EnrollmentStatus.INVALID_COURSE;
            }

            Learner learner = store.findLearner(learnerId).orElse(null);

            if (learner == null) {
                return EnrollmentStatus.INVALID_LEARNER;
            }

            // Check duplicate enrollment
            if (store.isEnrolled(courseId, learnerId)) {
                return EnrollmentStatus.ALREADY_ENROLLED;
            }

            // Check duplicate waitlist entry
            if (store.isWaitlisted(courseId, learnerId)) {
                return EnrollmentStatus.ALREADY_WAITLISTED;
            }

            // Validate prerequisites
            if (!isEligible(learner, course)) {
                return EnrollmentStatus.PREREQUISITE_NOT_MET;
            }

            // Check available capacity
            if (store.getEnrolledCount(courseId) < course.getCapacity()) {

                Enrollment enrollment =
                        new Enrollment(learnerId, courseId);

                if (store.addEnrollment(enrollment)) {
                    return EnrollmentStatus.ENROLLED;
                }
            }

            // Course is full: add learner to waitlist
            WaitlistEntry entry = new WaitlistEntry(
                    learnerId,
                    courseId,
                    store.nextWaitlistSequence()
            );

            if (store.addWaitlistEntry(entry)) {
                return EnrollmentStatus.WAITLISTED;
            }

            return EnrollmentStatus.ALREADY_WAITLISTED;
        });
    }

    // ------------------------------------------------
    // DROP LEARNER
    // ------------------------------------------------

    public EnrollmentStatus drop(Long learnerId, Long courseId) {

        if (courseId == null) {
            return EnrollmentStatus.INVALID_COURSE;
        }

        if (learnerId == null) {
            return EnrollmentStatus.INVALID_LEARNER;
        }

        return store.withCourseLock(courseId, () -> {

            if (store.findCourse(courseId).isEmpty()) {
                return EnrollmentStatus.INVALID_COURSE;
            }

            if (store.findLearner(learnerId).isEmpty()) {
                return EnrollmentStatus.INVALID_LEARNER;
            }

            // Check whether learner is enrolled
            if (!store.isEnrolled(courseId, learnerId)) {
                return EnrollmentStatus.NOT_ENROLLED;
            }

            // Remove enrollment
            store.removeEnrollment(courseId, learnerId);

            // Promote next eligible learner
            promoteNextEligible(courseId);

            return EnrollmentStatus.DROPPED;
        });
    }

    // ------------------------------------------------
    // PROMOTE NEXT ELIGIBLE LEARNER
    // ------------------------------------------------

    private void promoteNextEligible(Long courseId) {

        List<WaitlistEntry> waitlist =
                store.getWaitlistEntries(courseId);

        Course course = store.findCourse(courseId).orElseThrow();

        // Iterate in FIFO order
        for (WaitlistEntry entry : waitlist) {

            Learner learner = store.findLearner(entry.getLearnerId())
                    .orElse(null);

            // Skip missing learner records
            if (learner == null) {
                continue;
            }

            // Skip ineligible learners, retaining their position
            if (!isEligible(learner, course)) {
                continue;
            }

            Enrollment enrollment =
                    new Enrollment(learner.getId(), courseId);

            if (store.addEnrollment(enrollment)) {

                // Remove from waitlist after successful enrollment
                store.removeWaitlistEntry(
                        courseId,
                        learner.getId()
                );

                return;
            }
        }
    }

    // ------------------------------------------------
    // PREREQUISITE VALIDATION
    // ------------------------------------------------

    private boolean isEligible(Learner learner, Course course) {

        return learner.getCompletedCourseIds()
                .containsAll(course.getPrerequisiteCourseIds());
    }
}

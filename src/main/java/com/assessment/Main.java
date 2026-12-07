
package com.assessment;

import com.assessment.course.enums.EnrollmentStatus;
import com.assessment.course.model.Course;
import com.assessment.course.model.Learner;
import com.assessment.course.model.WaitlistEntry;
import com.assessment.course.repository.CourseRegistrationStore;
import com.assessment.course.service.EnrollmentService;

import java.util.List;
import java.util.Set;

public class Main {

    public static void main(String[] args) {

        // STEP 1: Initialize repository and service

        CourseRegistrationStore store =
                new CourseRegistrationStore();

        EnrollmentService service =
                new EnrollmentService(store);

        // STEP 2: Create course

        Course course = new Course(
                201L,
                "Advanced Java",
                2,
                Set.of(101L)
        );

        store.addCourse(course);

        // STEP 3: Create learners

        Learner ram = new Learner(
                1L,
                "Ram",
                Set.of(101L)
        );

        Learner raj = new Learner(
                2L,
                "Raj",
                Set.of(101L)
        );

        Learner arjun = new Learner(
                3L,
                "Arjun",
                Set.of(101L)
        );

        store.addLearner(ram);
        store.addLearner(raj);
        store.addLearner(arjun);

        // STEP 4: Enroll learners

        System.out.println("\n===== ENROLLMENT PROCESS =====");

        printResult(
                "Ram",
                service.enroll(1L, 201L)
        );

        printResult(
                "Raj",
                service.enroll(2L, 201L)
        );

        printResult(
                "Arjun",
                service.enroll(3L, 201L)
        );

        // STEP 5: Display current state

        displayCourseState(store, course);

        // STEP 6: Ram drops the course

        System.out.println("\n===== DROP PROCESS =====");

        EnrollmentStatus dropResult =
                service.drop(1L, 201L);

        printResult("Ram", dropResult);

        // STEP 7: Display final state

        displayCourseState(store, course);
    }

    private static void printResult(
            String learnerName,
            EnrollmentStatus status) {

        System.out.println(
                learnerName + " -> " + status
        );
    }

    private static void displayCourseState(
            CourseRegistrationStore store,
            Course course) {

        System.out.println("\n===== COURSE STATE =====");

        System.out.println("Course: " + course.getName());

        System.out.println(
                "Capacity: " + course.getCapacity()
        );

        System.out.println(
                "Enrolled: " +
                        store.getEnrolledCount(course.getId())
        );

        System.out.println(
                "Available seats: " +
                        (course.getCapacity() -
                                store.getEnrolledCount(course.getId()))
        );

        System.out.println("\nEnrolled learners:");

        for (long learnerId = 1; learnerId <= 3; learnerId++) {

            if (store.isEnrolled(course.getId(), learnerId)) {

                store.findLearner(learnerId)
                        .ifPresent(learner ->
                                System.out.println(
                                        "- " + learner.getName()
                                )
                        );
            }
        }

        System.out.println("\nWaitlisted learners:");

        List<WaitlistEntry> waitlist =
                store.getWaitlistEntries(course.getId());

        if (waitlist.isEmpty()) {
            System.out.println("No learners waiting.");
        } else {
            for (WaitlistEntry entry : waitlist) {

                store.findLearner(entry.getLearnerId())
                        .ifPresent(learner ->
                                System.out.println(
                                        "- " + learner.getName()
                                )
                        );
            }
        }
    }
}

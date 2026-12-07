
package com.assessment.course.repository;

import com.assessment.course.model.Course;
import com.assessment.course.model.Learner;
import com.assessment.course.model.Enrollment;
import com.assessment.course.model.WaitlistEntry;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import java.util.function.Supplier;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.atomic.AtomicLong;

public class CourseRegistrationStore {

    // Store courses using Course ID as key
    private final Map<Long, Course> courses =
            new ConcurrentHashMap<>();

    // Store learners using Learner ID as key
    private final Map<Long, Learner> learners =
            new ConcurrentHashMap<>();

    // Course ID -> (Learner ID -> Enrollment)
    private final Map<Long, Map<Long, Enrollment>> enrollments =
            new ConcurrentHashMap<>();

    // Course ID -> FIFO waitlist
    private final Map<Long, Deque<WaitlistEntry>> waitlists =
            new ConcurrentHashMap<>();

    // Shared course locks owned by this repository instance
    private final Map<Long, ReentrantLock> courseLocks =
            new ConcurrentHashMap<>();

    private final AtomicLong waitlistSequence = new AtomicLong(0);

    // ---------------- COURSE OPERATIONS ----------------

    public synchronized void addCourse(Course course) {

        Objects.requireNonNull(course, "Course cannot be null");

        Long courseId = course.getId();

        if (courses.containsKey(courseId)) {
            throw new IllegalArgumentException(
                    "Course already exists: " + courseId
            );
        }

        // Initialize course-specific structures first
        enrollments.put(courseId, new ConcurrentHashMap<>());
        waitlists.put(courseId, new ArrayDeque<>());

        // Publish the course only after initialization
        courses.put(courseId, course);
    }

    public Optional<Course> findCourse(Long courseId) {
        return Optional.ofNullable(courses.get(courseId));
    }

    // ---------------- LEARNER OPERATIONS ----------------

    public void addLearner(Learner learner) {

        Objects.requireNonNull(learner, "Learner cannot be null");

        Learner existing = learners.putIfAbsent(
                learner.getId(), learner
        );

        if (existing != null) {
            throw new IllegalArgumentException(
                    "Learner already exists: " + learner.getId()
            );
        }
    }

    public Optional<Learner> findLearner(Long learnerId) {
        return Optional.ofNullable(learners.get(learnerId));
    }

    // ---------------- ENROLLMENT OPERATIONS ----------------

    public boolean addEnrollment(Enrollment enrollment) {

        Map<Long, Enrollment> courseEnrollments =
                enrollments.get(enrollment.getCourseId());

        if (courseEnrollments == null) {
            return false;
        }

        return courseEnrollments.putIfAbsent(
                enrollment.getLearnerId(), enrollment
        ) == null;
    }

    public boolean isEnrolled(Long courseId, Long learnerId) {

        Map<Long, Enrollment> courseEnrollments =
                enrollments.get(courseId);

        return courseEnrollments != null
                && courseEnrollments.containsKey(learnerId);
    }

    public Optional<Enrollment> removeEnrollment(
            Long courseId, Long learnerId) {

        Map<Long, Enrollment> courseEnrollments =
                enrollments.get(courseId);

        if (courseEnrollments == null) {
            return Optional.empty();
        }

        return Optional.ofNullable(
                courseEnrollments.remove(learnerId)
        );
    }

    public int getEnrolledCount(Long courseId) {

        Map<Long, Enrollment> courseEnrollments =
                enrollments.get(courseId);

        return courseEnrollments == null
                ? 0
                : courseEnrollments.size();
    }

    // ---------------- WAITLIST OPERATIONS ----------------

    public boolean addWaitlistEntry(WaitlistEntry entry) {

        Deque<WaitlistEntry> waitlist =
                waitlists.get(entry.getCourseId());

        if (waitlist == null) {
            return false;
        }

        boolean alreadyExists = waitlist.stream()
                .anyMatch(existing ->
                        existing.getLearnerId()
                                .equals(entry.getLearnerId()));

        if (alreadyExists) {
            return false;
        }

        waitlist.addLast(entry);

        return true;
    }

    public boolean isWaitlisted(Long courseId, Long learnerId) {

        Deque<WaitlistEntry> waitlist = waitlists.get(courseId);

        return waitlist != null && waitlist.stream()
                .anyMatch(entry ->
                        entry.getLearnerId().equals(learnerId));
    }

    public List<WaitlistEntry> getWaitlistEntries(Long courseId) {

        Deque<WaitlistEntry> waitlist = waitlists.get(courseId);

        if (waitlist == null) {
            return List.of();
        }

        return List.copyOf(waitlist);
    }

    public boolean removeWaitlistEntry(
            Long courseId, Long learnerId) {

        Deque<WaitlistEntry> waitlist = waitlists.get(courseId);

        if (waitlist == null) {
            return false;
        }

        return waitlist.removeIf(entry ->
                entry.getLearnerId().equals(learnerId));
    }

    public int getWaitlistSize(Long courseId) {

        Deque<WaitlistEntry> waitlist = waitlists.get(courseId);

        return waitlist == null ? 0 : waitlist.size();
    }

    public <T> T withCourseLock(
            Long courseId,
            Supplier<T> action) {

        Objects.requireNonNull(courseId, "Course ID cannot be null");
        Objects.requireNonNull(action, "Action cannot be null");

        ReentrantLock lock = courseLocks.computeIfAbsent(
                courseId,
                id -> new ReentrantLock()
        );

        lock.lock();

        try {
            return action.get();
        } finally {
            lock.unlock();
        }
    }

    public long nextWaitlistSequence() {
        return waitlistSequence.incrementAndGet();
    }
}

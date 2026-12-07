package com.assessment.course.model;

import java.time.LocalDateTime;

public class Enrollment {

    private final Long learnerId;
    private final Long courseId;
    private final LocalDateTime enrolledAt;

    public Enrollment(Long learnerId, Long courseId) {
        this.learnerId = learnerId;
        this.courseId = courseId;
        this.enrolledAt = LocalDateTime.now();
    }

    public Long getLearnerId() {
        return learnerId;
    }

    public Long getCourseId() {
        return courseId;
    }

    public LocalDateTime getEnrolledAt() {
        return enrolledAt;
    }
}
package com.assessment.course.model;

import java.time.LocalDateTime;

public class WaitlistEntry {

    private final Long learnerId;
    private final Long courseId;
    private final long sequenceNumber;
    private final LocalDateTime joinedAt;

    public WaitlistEntry(Long learnerId,
                         Long courseId,
                         long sequenceNumber) {

        this.learnerId = learnerId;
        this.courseId = courseId;
        this.sequenceNumber = sequenceNumber;
        this.joinedAt = LocalDateTime.now();
    }

    public Long getLearnerId() {
        return learnerId;
    }

    public Long getCourseId() {
        return courseId;
    }

    public long getSequenceNumber() {
        return sequenceNumber;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }
}
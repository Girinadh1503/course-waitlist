package com.assessment.course.model;

import java.util.Set;

public class Learner {

    private final Long id;
    private final String name;
    private final Set<Long> completedCourseIds;

    public Learner(Long id,
                   String name,
                   Set<Long> completedCourseIds) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid learner ID");
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Learner name is required");
        }

        this.id = id;
        this.name = name;
        this.completedCourseIds = Set.copyOf(completedCourseIds);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Set<Long> getCompletedCourseIds() {
        return completedCourseIds;
    }
}
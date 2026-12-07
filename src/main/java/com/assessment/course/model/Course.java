package com.assessment.course.model;

import java.util.Set;

public class Course {

    private final Long id;
    private final String name;
    private final int capacity;
    private final Set<Long> prerequisiteCourseIds;

    public Course(Long id,
                  String name,
                  int capacity,
                  Set<Long> prerequisiteCourseIds) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid course ID");
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Course name is required");
        }

        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive");
        }

        this.id = id;
        this.name = name;
        this.capacity = capacity;
        this.prerequisiteCourseIds =
                Set.copyOf(prerequisiteCourseIds);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getCapacity() {
        return capacity;
    }

    public Set<Long> getPrerequisiteCourseIds() {
        return prerequisiteCourseIds;
    }
}
package com.courseflow;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

public record CourseConfiguration(String courseId, int capacity, Set<String> requiredPrerequisites) {
    public CourseConfiguration {
        courseId = Objects.requireNonNull(courseId, "courseId");
        requiredPrerequisites = Collections.unmodifiableSet(
                new LinkedHashSet<>(Objects.requireNonNull(requiredPrerequisites, "requiredPrerequisites")));
        if (capacity <= 0) {
            throw new IllegalArgumentException("Course capacity must be positive.");
        }
    }

    public Offering toOffering() {
        return new Offering(courseId, capacity, requiredPrerequisites);
    }
}

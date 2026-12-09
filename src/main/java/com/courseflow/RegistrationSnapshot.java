package com.courseflow;

import java.util.List;
import java.util.Objects;

public record RegistrationSnapshot(
        String courseId,
        int capacity,
        List<String> enrolledLearnerIds,
        List<String> waitlistedLearnerIds) {
    public RegistrationSnapshot {
        courseId = Objects.requireNonNull(courseId, "courseId");
        enrolledLearnerIds = List.copyOf(enrolledLearnerIds);
        waitlistedLearnerIds = List.copyOf(waitlistedLearnerIds);
    }
}

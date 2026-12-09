package com.courseflow;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

public record Offering(String id, int capacity, Set<String> requiredPrerequisites) {
    public Offering {
        id = Objects.requireNonNull(id, "id");
        requiredPrerequisites = Collections.unmodifiableSet(
                new LinkedHashSet<>(Objects.requireNonNull(requiredPrerequisites, "requiredPrerequisites")));
        if (capacity <= 0) {
            throw new IllegalArgumentException("Offering capacity must be positive.");
        }
    }
}

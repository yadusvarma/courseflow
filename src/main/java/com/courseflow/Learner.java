package com.courseflow;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

public record Learner(String id, Set<String> completedPrerequisites) {
    public Learner {
        id = Objects.requireNonNull(id, "id");
        completedPrerequisites = Collections.unmodifiableSet(
                new LinkedHashSet<>(Objects.requireNonNull(completedPrerequisites, "completedPrerequisites")));
    }
}

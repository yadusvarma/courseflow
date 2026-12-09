package com.courseflow;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public record OperationResult(
        RegistrationStatus status,
        String message,
        Optional<String> promotedLearnerId,
        Optional<Set<String>> missingPrerequisites) {
    public OperationResult {
        status = Objects.requireNonNull(status, "status");
        message = Objects.requireNonNull(message, "message");
        promotedLearnerId = Objects.requireNonNull(promotedLearnerId, "promotedLearnerId");
        missingPrerequisites = Objects.requireNonNull(missingPrerequisites, "missingPrerequisites")
                .map(values -> Collections.unmodifiableSet(new LinkedHashSet<>(values)));
    }

    public static OperationResult of(RegistrationStatus status, String message) {
        return new OperationResult(status, message, Optional.empty(), Optional.empty());
    }

    public static OperationResult promoted(RegistrationStatus status, String message, String learnerId) {
        return new OperationResult(status, message, Optional.of(learnerId), Optional.empty());
    }

    public static OperationResult ineligible(Set<String> missing) {
        return new OperationResult(
                RegistrationStatus.INELIGIBLE,
                "Learner is missing required prerequisites: " + String.join(", ", missing) + ".",
                Optional.empty(),
                Optional.of(missing));
    }
}

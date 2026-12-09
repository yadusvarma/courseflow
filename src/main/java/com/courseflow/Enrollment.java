package com.courseflow;

import java.util.Objects;

public record Enrollment(String learnerId) {
    public Enrollment {
        learnerId = Objects.requireNonNull(learnerId, "learnerId");
    }
}

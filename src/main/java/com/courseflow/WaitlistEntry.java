package com.courseflow;

import java.util.Objects;

public record WaitlistEntry(String learnerId, long sequence) {
    public WaitlistEntry {
        learnerId = Objects.requireNonNull(learnerId, "learnerId");
        if (sequence < 0) {
            throw new IllegalArgumentException("Waitlist sequence cannot be negative.");
        }
    }
}

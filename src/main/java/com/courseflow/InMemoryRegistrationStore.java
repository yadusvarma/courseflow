package com.courseflow;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class InMemoryRegistrationStore {
    private final Offering offering;
    private final Object lock = new Object();
    private RegistrationState state = new RegistrationState();

    public InMemoryRegistrationStore(Offering offering) {
        this.offering = Objects.requireNonNull(offering, "offering");
    }

    Object lock() {
        return lock;
    }

    RegistrationState currentState() {
        return state;
    }

    void commit(RegistrationState newState) {
        state = Objects.requireNonNull(newState, "newState");
    }

    Offering offering() {
        return offering;
    }

    public RegistrationSnapshot snapshot() {
        synchronized (lock) {
            List<String> enrolled = new ArrayList<>(state.enrollments.keySet());
            List<String> waitlisted = state.waitlist.stream().map(WaitlistEntry::learnerId).toList();
            return new RegistrationSnapshot(offering.id(), offering.capacity(), enrolled, waitlisted);
        }
    }
}

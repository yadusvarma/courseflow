package com.courseflow;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class RegistrationState {
    final Map<String, Learner> learners;
    final Map<String, Enrollment> enrollments;
    final List<WaitlistEntry> waitlist;
    long nextWaitlistSequence;

    RegistrationState() {
        this(new LinkedHashMap<>(), new LinkedHashMap<>(), new ArrayList<>(), 0);
    }

    private RegistrationState(
            Map<String, Learner> learners,
            Map<String, Enrollment> enrollments,
            List<WaitlistEntry> waitlist,
            long nextWaitlistSequence) {
        this.learners = learners;
        this.enrollments = enrollments;
        this.waitlist = waitlist;
        this.nextWaitlistSequence = nextWaitlistSequence;
    }

    RegistrationState copy() {
        return new RegistrationState(
                new LinkedHashMap<>(learners),
                new LinkedHashMap<>(enrollments),
                new ArrayList<>(waitlist),
                nextWaitlistSequence);
    }
}

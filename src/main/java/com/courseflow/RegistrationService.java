package com.courseflow;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public final class RegistrationService {
    private static final PromotionCommitHook NO_HOOK = learnerId -> { };
    private final InMemoryRegistrationStore store;
    private final PromotionCommitHook promotionCommitHook;

    public RegistrationService(InMemoryRegistrationStore store) {
        this(store, NO_HOOK);
    }

    RegistrationService(InMemoryRegistrationStore store, PromotionCommitHook promotionCommitHook) {
        this.store = Objects.requireNonNull(store, "store");
        this.promotionCommitHook = Objects.requireNonNull(promotionCommitHook, "promotionCommitHook");
    }

    public OperationResult apply(String learnerId, Collection<String> completedPrerequisites) {
        synchronized (store.lock()) {
            if (!validRequest(learnerId, completedPrerequisites)) {
                return OperationResult.of(RegistrationStatus.INVALID_REQUEST, "A valid learner ID and prerequisite list are required.");
            }

            Learner learner = new Learner(learnerId.trim(), normalizedPrerequisites(completedPrerequisites));
            RegistrationState current = store.currentState();
            if (current.enrollments.containsKey(learner.id())) {
                return OperationResult.of(
                        RegistrationStatus.DUPLICATE_ENROLLMENT, "Learner already has an active enrollment.");
            }
            if (containsWaitlistEntry(current, learner.id())) {
                return OperationResult.of(
                        RegistrationStatus.DUPLICATE_WAITLIST, "Learner already has a waitlist registration.");
            }

            Set<String> missing = missingPrerequisites(learner);
            if (!missing.isEmpty()) {
                return OperationResult.ineligible(missing);
            }

            RegistrationState staged = current.copy();
            String promoted = null;
            try {
                promoted = reconcileWaitlist(staged);
                staged.learners.put(learner.id(), learner);
                if (staged.enrollments.size() < store.offering().capacity()) {
                    staged.enrollments.put(learner.id(), new Enrollment(learner.id()));
                    validateState(staged);
                    store.commit(staged);
                    return promoted == null
                            ? OperationResult.of(RegistrationStatus.ENROLLED, "Learner enrolled.")
                            : OperationResult.promoted(
                                    RegistrationStatus.ENROLLED, "Learner enrolled after waitlist reconciliation.", promoted);
                }

                staged.waitlist.add(new WaitlistEntry(learner.id(), staged.nextWaitlistSequence++));
                validateState(staged);
                store.commit(staged);
                return promoted == null
                        ? OperationResult.of(RegistrationStatus.WAITLISTED, "Course is full; learner added to the waitlist.")
                        : OperationResult.promoted(
                                RegistrationStatus.WAITLISTED, "Learner added after existing waiters were promoted.", promoted);
            } catch (RecoverableOperationException exception) {
                return OperationResult.of(RegistrationStatus.OPERATION_FAILED, exception.getMessage());
            }
        }
    }

    public OperationResult drop(String learnerId) {
        synchronized (store.lock()) {
            if (!validIdentifier(learnerId)) {
                return OperationResult.of(RegistrationStatus.INVALID_REQUEST, "A valid learner ID is required.");
            }
            String normalizedId = learnerId.trim();
            RegistrationState current = store.currentState();
            if (!current.enrollments.containsKey(normalizedId)) {
                return OperationResult.of(RegistrationStatus.NOT_ENROLLED, "Learner has no active enrollment.");
            }

            RegistrationState staged = current.copy();
            staged.enrollments.remove(normalizedId);
            staged.learners.remove(normalizedId);
            try {
                String promoted = reconcileWaitlist(staged);
                validateState(staged);
                store.commit(staged);
                return promoted == null
                        ? OperationResult.of(RegistrationStatus.DROPPED, "Enrollment dropped; no eligible waiter was available.")
                        : OperationResult.promoted(RegistrationStatus.DROPPED, "Enrollment dropped and a waiter was promoted.", promoted);
            } catch (RecoverableOperationException exception) {
                return OperationResult.of(RegistrationStatus.OPERATION_FAILED, exception.getMessage());
            }
        }
    }

    public RegistrationSnapshot snapshot() {
        return store.snapshot();
    }

    void refreshWaitlistedLearner(Learner learner) {
        Objects.requireNonNull(learner, "learner");
        synchronized (store.lock()) {
            RegistrationState current = store.currentState();
            if (!containsWaitlistEntry(current, learner.id())) {
                throw new IllegalArgumentException("Only a currently waitlisted learner can be refreshed.");
            }
            RegistrationState staged = current.copy();
            staged.learners.put(learner.id(), learner);
            validateState(staged);
            store.commit(staged);
        }
    }

    private String reconcileWaitlist(RegistrationState staged) {
        String firstPromoted = null;
        while (staged.enrollments.size() < store.offering().capacity() && !staged.waitlist.isEmpty()) {
            WaitlistEntry entry = staged.waitlist.remove(0);
            Learner queuedLearner = staged.learners.get(entry.learnerId());
            if (queuedLearner == null) {
                throw new IllegalStateException("Waitlist entry has no learner profile: " + entry.learnerId());
            }
            if (!missingPrerequisites(queuedLearner).isEmpty()) {
                staged.learners.remove(queuedLearner.id());
                continue;
            }
            staged.enrollments.put(queuedLearner.id(), new Enrollment(queuedLearner.id()));
            if (firstPromoted == null) {
                firstPromoted = queuedLearner.id();
                promotionCommitHook.afterPromotion(firstPromoted);
            }
        }
        return firstPromoted;
    }

    private void validateState(RegistrationState candidate) {
        if (candidate.enrollments.size() > store.offering().capacity()) {
            throw new IllegalStateException("Enrollment capacity invariant violated.");
        }
        Set<String> registered = new LinkedHashSet<>(candidate.enrollments.keySet());
        if (registered.size() != candidate.enrollments.size()) {
            throw new IllegalStateException("Duplicate enrollment invariant violated.");
        }
        Set<String> queued = new LinkedHashSet<>();
        long previousSequence = -1;
        for (WaitlistEntry entry : candidate.waitlist) {
            if (!queued.add(entry.learnerId()) || registered.contains(entry.learnerId())) {
                throw new IllegalStateException("Enrollment and waitlist uniqueness invariant violated.");
            }
            if (!candidate.learners.containsKey(entry.learnerId())) {
                throw new IllegalStateException("Waitlist learner profile invariant violated.");
            }
            if (entry.sequence() <= previousSequence) {
                throw new IllegalStateException("Waitlist FIFO sequence invariant violated.");
            }
            previousSequence = entry.sequence();
        }
        for (String learnerId : registered) {
            Learner learner = candidate.learners.get(learnerId);
            if (learner == null || !missingPrerequisites(learner).isEmpty()) {
                throw new IllegalStateException("Enrolled learners must have a valid eligible profile.");
            }
        }
        if (!candidate.learners.keySet().containsAll(registered)
                || !candidate.learners.keySet().containsAll(queued)) {
            throw new IllegalStateException("Registration profile invariant violated.");
        }
    }

    private Set<String> missingPrerequisites(Learner learner) {
        Set<String> missing = new LinkedHashSet<>(store.offering().requiredPrerequisites());
        missing.removeAll(learner.completedPrerequisites());
        return missing;
    }

    private static boolean containsWaitlistEntry(RegistrationState state, String learnerId) {
        return state.waitlist.stream().anyMatch(entry -> entry.learnerId().equals(learnerId));
    }

    private static boolean validRequest(String learnerId, Collection<String> prerequisites) {
        if (!validIdentifier(learnerId) || prerequisites == null) {
            return false;
        }
        for (String prerequisite : prerequisites) {
            if (!validIdentifier(prerequisite)) {
                return false;
            }
        }
        return true;
    }

    private static boolean validIdentifier(String value) {
        if (value == null) {
            return false;
        }
        String normalized = value.trim();
        return normalized.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,63}");
    }

    private static Set<String> normalizedPrerequisites(Collection<String> prerequisites) {
        Set<String> normalized = new LinkedHashSet<>();
        for (String prerequisite : new ArrayList<>(prerequisites)) {
            normalized.add(prerequisite.trim());
        }
        return normalized;
    }
}

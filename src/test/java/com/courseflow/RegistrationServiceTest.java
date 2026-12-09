package com.courseflow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;

class RegistrationServiceTest {
    private static final Set<String> COMPLETED = Set.of("JAVA-101", "SQL-101");

    @Test
    void enrollsEligibleLearnerWhenCapacityIsAvailable() {
        RegistrationService service = service(2);

        OperationResult result = service.apply("A", COMPLETED);

        assertEquals(RegistrationStatus.ENROLLED, result.status());
        assertEquals(List.of("A"), service.snapshot().enrolledLearnerIds());
        assertTrue(service.snapshot().waitlistedLearnerIds().isEmpty());
    }

    @Test
    void waitlistsEligibleLearnerWhenOfferingIsFull() {
        RegistrationService service = service(1);
        service.apply("A", COMPLETED);

        OperationResult result = service.apply("B", COMPLETED);

        assertEquals(RegistrationStatus.WAITLISTED, result.status());
        assertEquals(List.of("B"), service.snapshot().waitlistedLearnerIds());
    }

    @Test
    void rejectsDuplicateEnrollmentAndDuplicateWaitlistWithoutMutation() {
        RegistrationService service = service(1);
        service.apply("A", COMPLETED);
        RegistrationSnapshot full = service.snapshot();

        assertEquals(RegistrationStatus.DUPLICATE_ENROLLMENT, service.apply("A", COMPLETED).status());
        assertEquals(RegistrationStatus.WAITLISTED, service.apply("B", COMPLETED).status());
        RegistrationSnapshot withWaiter = service.snapshot();
        assertEquals(RegistrationStatus.DUPLICATE_WAITLIST, service.apply("B", COMPLETED).status());

        assertEquals(full.enrolledLearnerIds(), withWaiter.enrolledLearnerIds());
        assertEquals(List.of("B"), service.snapshot().waitlistedLearnerIds());
    }

    @Test
    void rejectsIneligibleOrInvalidApplicationsWithoutStateChanges() {
        RegistrationService service = service(1);
        service.apply("A", COMPLETED);
        service.apply("B", COMPLETED);
        RegistrationSnapshot before = service.snapshot();

        OperationResult ineligible = service.apply("C", Set.of("JAVA-101"));
        assertEquals(RegistrationStatus.INELIGIBLE, ineligible.status());
        assertEquals(Set.of("SQL-101"), ineligible.missingPrerequisites().orElseThrow());
        assertEquals(before, service.snapshot());
        assertEquals(RegistrationStatus.DUPLICATE_ENROLLMENT, service.apply("A", COMPLETED).status());
        assertEquals(before, service.snapshot());
        assertEquals(RegistrationStatus.DUPLICATE_WAITLIST, service.apply("B", COMPLETED).status());
        assertEquals(before, service.snapshot());
        assertEquals(RegistrationStatus.INVALID_REQUEST, service.apply(" ", COMPLETED).status());
        assertEquals(before, service.snapshot());
        assertEquals(RegistrationStatus.INVALID_REQUEST, service.apply("D", List.of("")).status());
        assertEquals(before, service.snapshot());
    }

    @Test
    void laterFreshApplicationAfterEligibilityRejectionIsProcessedNormally() {
        RegistrationService service = service(1);

        assertEquals(RegistrationStatus.INELIGIBLE, service.apply("A", Set.of()).status());
        assertEquals(RegistrationStatus.ENROLLED, service.apply("A", COMPLETED).status());
    }

    @Test
    void droppingPromotesTheEarliestEligibleWaiterAndPreservesFifo() {
        RegistrationService service = service(1);
        service.apply("A", COMPLETED);
        service.apply("B", COMPLETED);
        service.apply("C", COMPLETED);

        OperationResult result = service.drop("A");

        assertEquals(RegistrationStatus.DROPPED, result.status());
        assertEquals("B", result.promotedLearnerId().orElseThrow());
        assertEquals(List.of("B"), service.snapshot().enrolledLearnerIds());
        assertEquals(List.of("C"), service.snapshot().waitlistedLearnerIds());
    }

    @Test
    void removesNewlyIneligibleWaiterAndContinuesToNextEligibleLearner() {
        RegistrationService service = service(1);
        service.apply("A", COMPLETED);
        service.apply("B", COMPLETED);
        service.apply("C", COMPLETED);
        service.refreshWaitlistedLearner(new Learner("B", Set.of("JAVA-101")));

        OperationResult result = service.drop("A");

        assertEquals("C", result.promotedLearnerId().orElseThrow());
        assertEquals(List.of("C"), service.snapshot().enrolledLearnerIds());
        assertTrue(service.snapshot().waitlistedLearnerIds().isEmpty());
    }

    @Test
    void leavesSeatVacantWhenAllWaitersAreIneligibleAndOptionAAllowsFreshApplicant() {
        RegistrationService service = service(1);
        service.apply("A", COMPLETED);
        service.apply("B", COMPLETED);
        service.refreshWaitlistedLearner(new Learner("B", Set.of()));

        assertEquals(RegistrationStatus.DROPPED, service.drop("A").status());
        assertTrue(service.snapshot().enrolledLearnerIds().isEmpty());
        assertTrue(service.snapshot().waitlistedLearnerIds().isEmpty());
        assertEquals(RegistrationStatus.ENROLLED, service.apply("C", COMPLETED).status());
    }

    @Test
    void reapplicationAfterRemovalReceivesANewTailPosition() {
        RegistrationService service = service(1);
        service.apply("A", COMPLETED);
        service.apply("B", COMPLETED);
        service.apply("C", COMPLETED);
        service.refreshWaitlistedLearner(new Learner("B", Set.of()));
        service.drop("A");

        service.apply("A", COMPLETED);
        assertEquals(RegistrationStatus.WAITLISTED, service.apply("B", COMPLETED).status());
        assertEquals(List.of("A", "B"), service.snapshot().waitlistedLearnerIds());
    }

    @Test
    void dropImmediatelyPromotesExistingWaiterBeforeLaterApplicantIsWaitlisted() {
        RegistrationService service = service(2);
        service.apply("A", COMPLETED);
        service.apply("B", COMPLETED);
        service.apply("C", COMPLETED);
        OperationResult drop = service.drop("A");

        OperationResult result = service.apply("D", COMPLETED);

        assertEquals("C", drop.promotedLearnerId().orElseThrow());
        assertEquals(RegistrationStatus.WAITLISTED, result.status());
        assertEquals(List.of("B", "C"), service.snapshot().enrolledLearnerIds());
        assertEquals(List.of("D"), service.snapshot().waitlistedLearnerIds());
    }

    @Test
    void invalidAndRepeatedDropsDoNotMutateState() {
        RegistrationService service = service(1);
        service.apply("A", COMPLETED);

        assertEquals(RegistrationStatus.INVALID_REQUEST, service.drop(null).status());
        assertEquals(RegistrationStatus.DROPPED, service.drop("A").status());
        RegistrationSnapshot afterFirstDrop = service.snapshot();
        assertEquals(RegistrationStatus.NOT_ENROLLED, service.drop("A").status());
        assertEquals(afterFirstDrop, service.snapshot());
    }

    @Test
    void failureAfterStagedPromotionRollsBackTheWholeDrop() {
        InMemoryRegistrationStore store = store(1);
        AtomicBoolean fail = new AtomicBoolean(true);
        RegistrationService service = new RegistrationService(store, learnerId -> {
            if (fail.getAndSet(false)) {
                throw new RecoverableOperationException("Injected failure before commit.");
            }
        });
        service.apply("A", COMPLETED);
        service.apply("C", COMPLETED);
        service.refreshWaitlistedLearner(new Learner("C", Set.of("JAVA-101")));
        service.apply("B", COMPLETED);
        service.apply("D", COMPLETED);
        RegistrationSnapshot before = service.snapshot();

        OperationResult result = service.drop("A");

        assertEquals(RegistrationStatus.OPERATION_FAILED, result.status());
        assertEquals(before, service.snapshot());
        assertEquals(List.of("A"), service.snapshot().enrolledLearnerIds());
        assertEquals(List.of("C", "B", "D"), service.snapshot().waitlistedLearnerIds());
    }

    @Test
    void unexpectedTechnicalExceptionIsNotConvertedToBusinessOutcomeAndStillRollsBack() {
        InMemoryRegistrationStore store = store(1);
        RegistrationService service = new RegistrationService(store, learnerId -> {
            throw new IllegalStateException("Unexpected defect.");
        });
        service.apply("A", COMPLETED);
        service.apply("B", COMPLETED);
        RegistrationSnapshot before = service.snapshot();

        assertThrows(IllegalStateException.class, () -> service.drop("A"));
        assertEquals(before, service.snapshot());
    }

    @Test
    void droppingAllowsFreshApplicationWithoutRestoringPriorPriority() {
        RegistrationService service = service(1);
        service.apply("A", COMPLETED);
        service.apply("B", COMPLETED);
        service.drop("A");

        assertEquals(RegistrationStatus.WAITLISTED, service.apply("A", COMPLETED).status());
        assertEquals(List.of("A"), service.snapshot().waitlistedLearnerIds());
    }

    @Test
    void aNewInMemoryStoreStartsWithNoRegistrationState() {
        Offering configuredOffering = new Offering("COURSE-101", 1, Set.of("JAVA-101"));
        RegistrationService firstRun = new RegistrationService(new InMemoryRegistrationStore(configuredOffering));
        firstRun.apply("A", Set.of("JAVA-101"));
        firstRun.apply("B", Set.of("JAVA-101"));

        RegistrationService restartedRun = new RegistrationService(new InMemoryRegistrationStore(configuredOffering));

        assertEquals("COURSE-101", restartedRun.snapshot().courseId());
        assertEquals(1, restartedRun.snapshot().capacity());
        assertTrue(restartedRun.snapshot().enrolledLearnerIds().isEmpty());
        assertTrue(restartedRun.snapshot().waitlistedLearnerIds().isEmpty());
    }

    @Test
    void resultValuesExposeStatusesAndOptionalPromotionDetails() {
        RegistrationService service = service(1);
        OperationResult enrolled = service.apply("A", COMPLETED);
        service.apply("B", COMPLETED);
        OperationResult dropped = service.drop("A");

        assertEquals(RegistrationStatus.ENROLLED, enrolled.status());
        assertEquals(RegistrationStatus.DROPPED, dropped.status());
        assertEquals("B", dropped.promotedLearnerId().orElseThrow());
        assertFalse(enrolled.promotedLearnerId().isPresent());
    }

    private static RegistrationService service(int capacity) {
        return new RegistrationService(store(capacity));
    }

    private static InMemoryRegistrationStore store(int capacity) {
        return new InMemoryRegistrationStore(new Offering("COURSE-101", capacity, Set.of("JAVA-101", "SQL-101")));
    }
}

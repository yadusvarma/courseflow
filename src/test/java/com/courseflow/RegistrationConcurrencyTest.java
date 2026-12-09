package com.courseflow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;

class RegistrationConcurrencyTest {
    private static final Set<String> COMPLETED = Set.of("JAVA-101");

    @Test
    void concurrentFinalSeatApplicationsCannotExceedCapacity() throws Exception {
        InMemoryRegistrationStore store = new InMemoryRegistrationStore(new Offering("C-1", 1, Set.of("JAVA-101")));
        RegistrationService firstService = new RegistrationService(store);
        RegistrationService secondService = new RegistrationService(store);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Future<OperationResult> first = executor.submit(() -> applyTogether(firstService, "A", ready, start));
            Future<OperationResult> second = executor.submit(() -> applyTogether(secondService, "B", ready, start));
            ready.await();
            start.countDown();
            List<OperationResult> results = List.of(first.get(), second.get());

            assertEquals(1, results.stream().filter(r -> r.status() == RegistrationStatus.ENROLLED).count());
            assertEquals(1, results.stream().filter(r -> r.status() == RegistrationStatus.WAITLISTED).count());
            assertEquals(1, firstService.snapshot().enrolledLearnerIds().size());
            assertEquals(1, firstService.snapshot().waitlistedLearnerIds().size());
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void concurrentDuplicateDropsProduceExactlyOneSuccessfulTransition() throws Exception {
        InMemoryRegistrationStore store = new InMemoryRegistrationStore(new Offering("C-1", 1, Set.of("JAVA-101")));
        RegistrationService service = new RegistrationService(store);
        service.apply("A", COMPLETED);
        service.apply("B", COMPLETED);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Future<OperationResult> first = executor.submit(() -> dropTogether(service, ready, start));
            Future<OperationResult> second = executor.submit(() -> dropTogether(service, ready, start));
            ready.await();
            start.countDown();
            List<OperationResult> results = List.of(first.get(), second.get());

            assertEquals(1, results.stream().filter(r -> r.status() == RegistrationStatus.DROPPED).count());
            assertEquals(1, results.stream().filter(r -> r.status() == RegistrationStatus.NOT_ENROLLED).count());
            assertEquals(List.of("B"), service.snapshot().enrolledLearnerIds());
            assertTrue(service.snapshot().waitlistedLearnerIds().isEmpty());
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void concurrentDropAndApplicationPreserveCapacityAndUniqueRegistration() throws Exception {
        InMemoryRegistrationStore store = new InMemoryRegistrationStore(new Offering("C-1", 1, Set.of("JAVA-101")));
        RegistrationService service = new RegistrationService(store);
        service.apply("A", COMPLETED);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Future<OperationResult> drop = executor.submit(() -> dropTogether(service, ready, start));
            Future<OperationResult> apply = executor.submit(() -> applyTogether(service, "B", ready, start));
            ready.await();
            start.countDown();
            drop.get();
            apply.get();

            RegistrationSnapshot snapshot = service.snapshot();
            assertTrue(snapshot.enrolledLearnerIds().size() <= snapshot.capacity());
            assertTrue(snapshot.enrolledLearnerIds().stream().noneMatch(snapshot.waitlistedLearnerIds()::contains));
            assertEquals(1, snapshot.enrolledLearnerIds().size() + snapshot.waitlistedLearnerIds().size());
        } finally {
            executor.shutdownNow();
        }
    }

    private static OperationResult applyTogether(
            RegistrationService service, String learnerId, CountDownLatch ready, CountDownLatch start) throws InterruptedException {
        ready.countDown();
        start.await();
        return service.apply(learnerId, COMPLETED);
    }

    private static OperationResult dropTogether(
            RegistrationService service, CountDownLatch ready, CountDownLatch start) throws InterruptedException {
        ready.countDown();
        start.await();
        return service.drop("A");
    }
}

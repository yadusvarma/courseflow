package com.courseflow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ApplicationConfigurationLifecycleTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void runningServiceKeepsItsStartupConfigurationWhenPropertiesChange() throws IOException {
        Path configuration = writeConfiguration("COURSE-101", 1, "JAVA-101");
        RegistrationService service = Main.createService(configuration);

        assertEquals(RegistrationStatus.ENROLLED, service.apply("ALPHA", Set.of("JAVA-101")).status());
        writeConfiguration(configuration, "COURSE-102", 2, "SQL-101");

        assertEquals("COURSE-101", service.snapshot().courseId());
        assertEquals(1, service.snapshot().capacity());
        assertTrue(Files.readString(configuration).contains("course.id=COURSE-102"));
        assertEquals(RegistrationStatus.WAITLISTED, service.apply("BETA", Set.of("JAVA-101")).status());
        assertEquals(RegistrationStatus.INELIGIBLE, service.apply("GAMMA", Set.of("SQL-101")).status());
        assertEquals("COURSE-101", service.snapshot().courseId());
        assertEquals(1, service.snapshot().capacity());
        assertEquals(Set.of("ALPHA"), Set.copyOf(service.snapshot().enrolledLearnerIds()));
        assertEquals(List.of("BETA"), service.snapshot().waitlistedLearnerIds());
    }

    @Test
    void newStartupReloadsExternalConfigurationAndStartsWithEmptyRegistrationState() throws IOException {
        Path configuration = writeConfiguration("COURSE-101", 1, "JAVA-101");
        RegistrationService firstRun = Main.createService(configuration);
        assertEquals(RegistrationStatus.ENROLLED, firstRun.apply("ALPHA", Set.of("JAVA-101")).status());
        assertEquals(RegistrationStatus.WAITLISTED, firstRun.apply("BETA", Set.of("JAVA-101")).status());

        writeConfiguration(configuration, "COURSE-102", 2, "SQL-101");
        RegistrationService restartedRun = Main.createService(configuration);

        assertTrue(Files.readString(configuration).contains("course.id=COURSE-102"));
        assertEquals("COURSE-102", restartedRun.snapshot().courseId());
        assertEquals(2, restartedRun.snapshot().capacity());
        assertTrue(restartedRun.snapshot().enrolledLearnerIds().isEmpty());
        assertTrue(restartedRun.snapshot().waitlistedLearnerIds().isEmpty());
        assertEquals(RegistrationStatus.ENROLLED, restartedRun.apply("GAMMA", Set.of("SQL-101")).status());
        assertEquals(RegistrationStatus.INELIGIBLE, restartedRun.apply("DELTA", Set.of("JAVA-101")).status());
        assertEquals(Set.of("GAMMA"), Set.copyOf(restartedRun.snapshot().enrolledLearnerIds()));
    }

    private Path writeConfiguration(String courseId, int capacity, String prerequisites) throws IOException {
        Path configuration = temporaryDirectory.resolve("courseflow.properties");
        writeConfiguration(configuration, courseId, capacity, prerequisites);
        return configuration;
    }

    private static void writeConfiguration(Path path, String courseId, int capacity, String prerequisites)
            throws IOException {
        Files.writeString(path, "course.id=" + courseId + "\n"
                + "course.capacity=" + capacity + "\n"
                + "course.required-prerequisites=" + prerequisites + "\n");
    }
}

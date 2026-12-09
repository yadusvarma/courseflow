package com.courseflow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CourseConfigurationLoaderTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void loadsAndNormalizesValidConfiguration() throws IOException {
        Path file = write("course.id= COURSE-101 \ncourse.capacity=2\n"
                + "course.required-prerequisites= JAVA-101, SQL-101, JAVA-101 \n");

        CourseConfiguration result = CourseConfigurationLoader.load(file);

        assertEquals("COURSE-101", result.courseId());
        assertEquals(2, result.capacity());
        assertEquals(Set.of("JAVA-101", "SQL-101"), result.requiredPrerequisites());
        assertThrows(UnsupportedOperationException.class, () -> result.requiredPrerequisites().add("X"));
    }

    @Test
    void acceptsAnExplicitlyEmptyPrerequisiteSet() throws IOException {
        Path file = write("course.id=COURSE-101\ncourse.capacity=1\ncourse.required-prerequisites=\n");

        assertEquals(Set.of(), CourseConfigurationLoader.load(file).requiredPrerequisites());
    }

    @Test
    void rejectsMissingSettingsAndMissingFileWithClearDiagnostics() {
        ConfigurationException missingSetting = assertThrows(
                ConfigurationException.class,
                () -> CourseConfigurationLoader.load(writeUnchecked("course.id=COURSE-101\ncourse.capacity=1\n")));
        assertTrue(missingSetting.getMessage().contains("course.required-prerequisites"));

        ConfigurationException missingFile = assertThrows(
                ConfigurationException.class,
                () -> CourseConfigurationLoader.load(temporaryDirectory.resolve("missing.properties")));
        assertTrue(missingFile.getMessage().contains("Unable to load course configuration"));
    }

    @Test
    void rejectsInvalidCourseIdsCapacitiesAndPrerequisiteEntries() throws IOException {
        assertInvalid("course.id=\ncourse.capacity=1\ncourse.required-prerequisites=\n", "course.id");
        assertInvalid("course.id=invalid id\ncourse.capacity=1\ncourse.required-prerequisites=\n", "course.id");
        assertInvalid("course.id=COURSE-101\ncourse.capacity=0\ncourse.required-prerequisites=\n", "course.capacity");
        assertInvalid("course.id=COURSE-101\ncourse.capacity=-1\ncourse.required-prerequisites=\n",
                "course.capacity");
        assertInvalid("course.id=COURSE-101\ncourse.capacity=not-a-number\ncourse.required-prerequisites=\n",
                "course.capacity");
        assertInvalid("course.id=COURSE-101\ncourse.capacity=1\n", "course.required-prerequisites");
        assertInvalid("course.id=COURSE-101\ncourse.capacity=1\ncourse.required-prerequisites=A,,B\n",
                "blank entries");
    }

    @Test
    void configuredPrerequisitesControlEligibilityWithoutChangingApplicationCode() throws IOException {
        Path first = write("course.id=COURSE-101\ncourse.capacity=1\ncourse.required-prerequisites=JAVA-101\n");
        CourseConfiguration firstConfiguration = CourseConfigurationLoader.load(first);
        Path second = write("course.id=COURSE-101\ncourse.capacity=1\ncourse.required-prerequisites=SQL-101\n");
        CourseConfiguration secondConfiguration = CourseConfigurationLoader.load(second);

        RegistrationService firstService = new RegistrationService(
                new InMemoryRegistrationStore(firstConfiguration.toOffering()));
        RegistrationService secondService = new RegistrationService(
                new InMemoryRegistrationStore(secondConfiguration.toOffering()));

        assertEquals(RegistrationStatus.ENROLLED, firstService.apply("A", Set.of("JAVA-101")).status());
        assertEquals(RegistrationStatus.INELIGIBLE, secondService.apply("A", Set.of("JAVA-101")).status());
    }

    private void assertInvalid(String content, String expectedMessage) throws IOException {
        ConfigurationException exception = assertThrows(
                ConfigurationException.class, () -> CourseConfigurationLoader.load(write(content)));
        assertTrue(exception.getMessage().contains(expectedMessage));
    }

    private Path write(String content) throws IOException {
        Path file = temporaryDirectory.resolve("course.properties");
        Files.writeString(file, content);
        return file;
    }

    private Path writeUnchecked(String content) {
        try {
            return write(content);
        } catch (IOException exception) {
            throw new AssertionError(exception);
        }
    }
}

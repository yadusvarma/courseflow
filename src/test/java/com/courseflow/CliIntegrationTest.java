package com.courseflow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import org.junit.jupiter.api.Test;

class CliIntegrationTest {
    @Test
    void cliDelegatesApplicationsDropsAndStatusToRegistrationService() throws Exception {
        RegistrationService service = new RegistrationService(
                new InMemoryRegistrationStore(new Offering("COURSE-101", 1, Set.of("JAVA-101"))));
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        String input = "apply\nA\nJAVA-101\napply\nB\nJAVA-101\nstatus\ndrop\nA\nstatus\nexit\n";

        CourseFlowCli.run(
                new BufferedReader(new StringReader(input)),
                new PrintStream(bytes, true, StandardCharsets.UTF_8),
                service);

        String output = bytes.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("ENROLLED: Learner enrolled."));
        assertTrue(output.contains("WAITLISTED: Course is full"));
        assertTrue(output.contains("DROPPED: Enrollment dropped"));
        assertTrue(output.contains("Promoted learner: B"));
        assertTrue(output.contains("Enrollment: 1/1 [B]"));
        assertEquals("B", service.snapshot().enrolledLearnerIds().get(0));
    }
}

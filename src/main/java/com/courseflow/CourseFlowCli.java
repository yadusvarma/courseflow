package com.courseflow;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public final class CourseFlowCli {
    private CourseFlowCli() {
    }

    public static void run(BufferedReader input, PrintStream output, RegistrationService service) throws IOException {
        output.println("CourseFlow - " + service.snapshot().courseId());
        output.println("Commands: apply, drop, status, exit");
        while (true) {
            output.print("> ");
            output.flush();
            String command = input.readLine();
            if (command == null || command.trim().equalsIgnoreCase("exit")) {
                output.println("Goodbye.");
                return;
            }
            switch (command.trim().toLowerCase(Locale.ROOT)) {
                case "apply" -> apply(input, output, service);
                case "drop" -> drop(input, output, service);
                case "status" -> showStatus(output, service.snapshot());
                case "" -> {
                }
                default -> output.println("Unknown command. Enter apply, drop, status, or exit.");
            }
        }
    }

    private static void apply(BufferedReader input, PrintStream output, RegistrationService service) throws IOException {
        output.print("Learner ID: ");
        output.flush();
        String learnerId = input.readLine();
        if (learnerId == null) {
            output.println("Input ended.");
            return;
        }
        output.print("Completed prerequisite IDs (comma-separated, blank if none): ");
        output.flush();
        String prerequisites = input.readLine();
        if (prerequisites == null) {
            output.println("Input ended.");
            return;
        }
        List<String> completed = prerequisites.isBlank()
                ? List.of()
                : Arrays.stream(prerequisites.split(",", -1)).map(String::trim).toList();
        displayResult(output, service.apply(learnerId, completed));
    }

    private static void drop(BufferedReader input, PrintStream output, RegistrationService service) throws IOException {
        output.print("Learner ID: ");
        output.flush();
        String learnerId = input.readLine();
        if (learnerId == null) {
            output.println("Input ended.");
            return;
        }
        displayResult(output, service.drop(learnerId));
    }

    private static void showStatus(PrintStream output, RegistrationSnapshot snapshot) {
        output.println("Course: " + snapshot.courseId());
        output.println("Enrollment: " + snapshot.enrolledLearnerIds().size() + "/" + snapshot.capacity()
                + " " + snapshot.enrolledLearnerIds());
        output.println("Waitlist: " + snapshot.waitlistedLearnerIds());
    }

    private static void displayResult(PrintStream output, OperationResult result) {
        output.println(result.status() + ": " + result.message());
        result.promotedLearnerId().ifPresent(id -> output.println("Promoted learner: " + id));
    }

    public static void main(String[] args) throws IOException {
        run(new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)), System.out, Main.createService());
    }
}

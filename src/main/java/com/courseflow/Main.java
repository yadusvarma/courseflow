package com.courseflow;

import java.io.IOException;
import java.nio.file.Path;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) throws IOException {
        CourseFlowCli.main(args);
    }

    static RegistrationService createService() {
        Path configuration = Path.of(System.getProperty("courseflow.config", "config/courseflow.properties"));
        return createService(configuration);
    }

    static RegistrationService createService(Path configuration) {
        CourseConfiguration courseConfiguration = CourseConfigurationLoader.load(configuration);
        InMemoryRegistrationStore store = new InMemoryRegistrationStore(courseConfiguration.toOffering());
        return new RegistrationService(store);
    }
}

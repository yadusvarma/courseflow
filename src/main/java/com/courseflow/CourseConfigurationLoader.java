package com.courseflow;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Pattern;

public final class CourseConfigurationLoader {
    private static final Pattern IDENTIFIER = Pattern.compile("[A-Za-z0-9][A-Za-z0-9._-]{0,63}");

    private CourseConfigurationLoader() {
    }

    public static CourseConfiguration load(Path path) {
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(path)) {
            properties.load(input);
        } catch (IOException exception) {
            throw new ConfigurationException("Unable to load course configuration at " + path + ".", exception);
        }

        String courseId = required(properties, "course.id");
        validateIdentifier(courseId, "course.id");

        String capacityText = required(properties, "course.capacity");
        int capacity;
        try {
            capacity = Integer.parseInt(capacityText);
        } catch (NumberFormatException exception) {
            throw new ConfigurationException("course.capacity must be a positive integer.", exception);
        }
        if (capacity <= 0) {
            throw new ConfigurationException("course.capacity must be a positive integer.");
        }

        String prerequisiteText = required(properties, "course.required-prerequisites");
        Set<String> prerequisites = parsePrerequisites(prerequisiteText);
        return new CourseConfiguration(courseId, capacity, prerequisites);
    }

    private static String required(Properties properties, String key) {
        if (!properties.containsKey(key)) {
            throw new ConfigurationException("Missing required setting: " + key + ".");
        }
        return properties.getProperty(key).trim();
    }

    private static Set<String> parsePrerequisites(String value) {
        Set<String> prerequisites = new LinkedHashSet<>();
        if (value.isEmpty()) {
            return prerequisites;
        }
        for (String item : value.split(",", -1)) {
            String prerequisite = item.trim();
            if (prerequisite.isEmpty()) {
                throw new ConfigurationException(
                        "course.required-prerequisites cannot contain blank entries.");
            }
            validateIdentifier(prerequisite, "course.required-prerequisites");
            prerequisites.add(prerequisite);
        }
        return prerequisites;
    }

    static void validateIdentifier(String value, String property) {
        if (!IDENTIFIER.matcher(value).matches()) {
            throw new ConfigurationException(property + " must be a valid identifier.");
        }
    }
}

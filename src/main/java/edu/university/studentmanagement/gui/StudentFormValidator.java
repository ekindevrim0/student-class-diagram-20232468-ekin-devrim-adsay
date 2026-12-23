package edu.university.studentmanagement.gui;

import java.util.ArrayList;
import java.util.List;

/**
 * Checks that the form has a value in every required field.
 * The detailed student rules stay in the {@code Student} class and are enforced by the API.
 */
public final class StudentFormValidator {

    private StudentFormValidator() {
    }

    public static List<String> missingFields(
            String studentId, String firstName, String lastName, String email, String major) {
        List<String> missing = new ArrayList<>();
        addIfBlank(missing, studentId, "Student ID");
        addIfBlank(missing, firstName, "First name");
        addIfBlank(missing, lastName, "Last name");
        addIfBlank(missing, email, "Email");
        addIfBlank(missing, major, "Major");
        return missing;
    }

    private static void addIfBlank(List<String> missing, String value, String label) {
        if (value == null || value.isBlank()) {
            missing.add(label);
        }
    }
}

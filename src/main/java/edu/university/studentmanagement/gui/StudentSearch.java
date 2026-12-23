package edu.university.studentmanagement.gui;

import edu.university.studentmanagement.api.dto.StudentResponse;
import java.util.List;
import java.util.Locale;

/**
 * Filters students already loaded from the API. Searching does not change any student.
 */
public final class StudentSearch {

    private StudentSearch() {
    }

    public static List<StudentResponse> filter(List<StudentResponse> students, String query) {
        String needle = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        if (needle.isEmpty()) {
            return List.copyOf(students);
        }
        return students.stream()
                .filter(student -> matches(student, needle))
                .toList();
    }

    private static boolean matches(StudentResponse student, String needle) {
        return contains(student.studentId(), needle)
                || contains(student.firstName(), needle)
                || contains(student.lastName(), needle)
                || contains(student.fullName(), needle);
    }

    private static boolean contains(String value, String needle) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(needle);
    }
}

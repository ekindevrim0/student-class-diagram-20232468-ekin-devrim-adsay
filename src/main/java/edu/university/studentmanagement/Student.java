package edu.university.studentmanagement;

import java.util.Locale;

/**
 * A student who can be registered and enrolled in courses.
 */
public class Student {

    private static final int MIN_ID_LENGTH = 4;
    private static final int MAX_ID_LENGTH = 20;
    private static final int MAX_NAME_LENGTH = 50;
    private static final int MAX_MAJOR_LENGTH = 80;

    private final String studentId;
    private final String firstName;
    private final String lastName;
    private final String email;
    private final String major;

    /**
     * Creates a student after checking that every field is usable.
     *
     * @param studentId identifier that stays unique inside the registry
     * @param firstName given name, or given names
     * @param lastName  family name
     * @param email     contact email address
     * @param major     program of study
     */
    public Student(String studentId, String firstName, String lastName, String email, String major) {
        this.studentId = validateStudentId(studentId);
        this.firstName = validateName(firstName, "First name");
        this.lastName = validateName(lastName, "Last name");
        this.email = validateEmail(email);
        this.major = validateMajor(major);
    }

    public String getStudentId() {
        return studentId;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public String getEmail() {
        return email;
    }

    public String getMajor() {
        return major;
    }

    @Override
    public String toString() {
        return "Student{studentId='" + studentId + "', name='" + getFullName()
                + "', email='" + email + "', major='" + major + "'}";
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Student student)) {
            return false;
        }
        return studentId.equals(student.studentId);
    }

    @Override
    public int hashCode() {
        return studentId.hashCode();
    }

    private static String validateStudentId(String studentId) {
        String value = requireText(studentId, "Student ID");
        if (value.length() < MIN_ID_LENGTH || value.length() > MAX_ID_LENGTH || !value.matches("[A-Za-z0-9-]+")) {
            throw new IllegalArgumentException("Student ID must be 4 to 20 letters, digits, or hyphens.");
        }
        return value;
    }

    private static String validateName(String name, String label) {
        String value = requireText(name, label);
        if (value.length() > MAX_NAME_LENGTH || !value.matches("\\p{L}[\\p{L} .'-]*")) {
            throw new IllegalArgumentException(
                    label + " must start with a letter and contain only letters, spaces, apostrophes, or hyphens.");
        }
        return value;
    }

    private static String validateEmail(String email) {
        String value = requireText(email, "Email").toLowerCase(Locale.ROOT);
        if (!value.matches("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")) {
            throw new IllegalArgumentException("Email address is not valid.");
        }
        return value;
    }

    private static String validateMajor(String major) {
        String value = requireText(major, "Major");
        if (value.length() < 2 || value.length() > MAX_MAJOR_LENGTH || !value.matches(".*\\p{L}.*")) {
            throw new IllegalArgumentException("Major must contain letters and be 2 to 80 characters.");
        }
        return value;
    }

    private static String requireText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        return value.trim();
    }
}

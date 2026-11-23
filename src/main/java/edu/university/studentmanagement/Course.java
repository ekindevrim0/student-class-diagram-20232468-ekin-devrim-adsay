package edu.university.studentmanagement;

import java.util.Locale;

/**
 * A course that students can enroll in.
 */
public class Course {

    private static final int MIN_CREDITS = 1;
    private static final int MAX_CREDITS = 30;
    private static final int MIN_CAPACITY = 1;
    private static final int MAX_CAPACITY = 500;
    private static final int MIN_NAME_LENGTH = 2;
    private static final int MAX_NAME_LENGTH = 100;

    private final String courseCode;
    private final String courseName;
    private final int credits;
    private final int capacity;

    /**
     * Creates a course after checking the code, name, credits, and capacity.
     *
     * @param courseCode short code such as SE201; stored in upper case
     * @param courseName descriptive course title
     * @param credits    credit value from 1 to 30
     * @param capacity   maximum number of active enrollments, from 1 to 500
     */
    public Course(String courseCode, String courseName, int credits, int capacity) {
        this.courseCode = validateCourseCode(courseCode);
        this.courseName = validateCourseName(courseName);
        this.credits = validateCredits(credits);
        this.capacity = validateCapacity(capacity);
    }

    public String getCourseCode() {
        return courseCode;
    }

    public String getCourseName() {
        return courseName;
    }

    public int getCredits() {
        return credits;
    }

    public int getCapacity() {
        return capacity;
    }

    @Override
    public String toString() {
        return "Course{courseCode='" + courseCode + "', courseName='" + courseName
                + "', credits=" + credits + ", capacity=" + capacity + "}";
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Course course)) {
            return false;
        }
        return courseCode.equals(course.courseCode);
    }

    @Override
    public int hashCode() {
        return courseCode.hashCode();
    }

    private static String validateCourseCode(String courseCode) {
        String value = requireText(courseCode, "Course code").toUpperCase(Locale.ROOT);
        if (!value.matches("[A-Z]{2,4}[0-9]{3}")) {
            throw new IllegalArgumentException(
                    "Course code must use 2 to 4 letters followed by 3 digits, for example SE201.");
        }
        return value;
    }

    private static String validateCourseName(String courseName) {
        String value = requireText(courseName, "Course name");
        if (value.length() < MIN_NAME_LENGTH || value.length() > MAX_NAME_LENGTH || !value.matches(".*\\p{L}.*")) {
            throw new IllegalArgumentException("Course name must contain letters and be 2 to 100 characters.");
        }
        return value;
    }

    private static int validateCredits(int credits) {
        if (credits < MIN_CREDITS || credits > MAX_CREDITS) {
            throw new IllegalArgumentException("Credits must be between 1 and 30.");
        }
        return credits;
    }

    private static int validateCapacity(int capacity) {
        if (capacity < MIN_CAPACITY || capacity > MAX_CAPACITY) {
            throw new IllegalArgumentException("Capacity must be between 1 and 500.");
        }
        return capacity;
    }

    private static String requireText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        return value.trim();
    }
}

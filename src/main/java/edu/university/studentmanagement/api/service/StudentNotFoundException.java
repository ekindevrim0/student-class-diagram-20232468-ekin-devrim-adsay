package edu.university.studentmanagement.api.service;

/**
 * Thrown when no student has the requested student ID.
 */
public class StudentNotFoundException extends RuntimeException {

    public StudentNotFoundException(String studentId) {
        super("Student not found: " + studentId);
    }
}

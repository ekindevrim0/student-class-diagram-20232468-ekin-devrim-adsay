package edu.university.studentmanagement.api.service;

/**
 * Thrown when a new student uses a student ID that is already taken.
 */
public class DuplicateStudentException extends RuntimeException {

    public DuplicateStudentException(String studentId) {
        super("Student already exists: " + studentId);
    }
}

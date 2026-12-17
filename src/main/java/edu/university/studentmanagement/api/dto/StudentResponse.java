package edu.university.studentmanagement.api.dto;

import edu.university.studentmanagement.Student;

/**
 * JSON representation of a student returned by the API.
 */
public record StudentResponse(
        String studentId,
        String firstName,
        String lastName,
        String fullName,
        String email,
        String major) {

    public static StudentResponse from(Student student) {
        return new StudentResponse(
                student.getStudentId(),
                student.getFirstName(),
                student.getLastName(),
                student.getFullName(),
                student.getEmail(),
                student.getMajor());
    }
}

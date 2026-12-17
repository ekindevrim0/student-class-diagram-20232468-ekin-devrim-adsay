package edu.university.studentmanagement.api.dto;

/**
 * JSON body for creating or updating a student.
 * {@code studentId} is required when a student is created. It can be left out of an update,
 * but when it is present it must match the ID in the URL.
 */
public record StudentRequest(String studentId, String firstName, String lastName, String email, String major) {
}

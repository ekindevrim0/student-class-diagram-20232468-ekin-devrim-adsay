package edu.university.studentmanagement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class EnrollmentTest {

    private final Student student = new Student(
            "20232468", "Ekin Devrim", "Adsay", "ekin.devrim.adsay@university.edu", "Software Engineering");
    private final Course course = new Course("SE201", "Object-Oriented Design", 4, 30);

    @Test
    void createsAnActiveEnrollment() {
        Enrollment enrollment = new Enrollment(
                "E001", student, course, LocalDate.of(2026, 11, 23), EnrollmentStatus.ACTIVE);

        assertEquals("E001", enrollment.getEnrollmentId());
        assertEquals(student, enrollment.getStudent());
        assertEquals(course, enrollment.getCourse());
        assertEquals(LocalDate.of(2026, 11, 23), enrollment.getEnrollmentDate());
        assertEquals(EnrollmentStatus.ACTIVE, enrollment.getEnrollmentStatus());
    }

    @Test
    void rejectsMissingAssociationData() {
        LocalDate date = LocalDate.of(2026, 11, 23);
        assertThrows(IllegalArgumentException.class, () ->
                new Enrollment(" ", student, course, date, EnrollmentStatus.ACTIVE));
        assertThrows(IllegalArgumentException.class, () ->
                new Enrollment("E001", null, course, date, EnrollmentStatus.ACTIVE));
        assertThrows(IllegalArgumentException.class, () ->
                new Enrollment("E001", student, null, date, EnrollmentStatus.ACTIVE));
        assertThrows(IllegalArgumentException.class, () ->
                new Enrollment("E001", student, course, null, EnrollmentStatus.ACTIVE));
        assertThrows(IllegalArgumentException.class, () ->
                new Enrollment("E001", student, course, date, null));
    }

    @Test
    void dropsAndCompletesOnlyAnActiveEnrollment() {
        Enrollment dropped = enrollment();
        dropped.drop();
        assertEquals(EnrollmentStatus.DROPPED, dropped.getEnrollmentStatus());
        assertThrows(IllegalStateException.class, dropped::drop);

        Enrollment completed = enrollment();
        completed.complete();
        assertEquals(EnrollmentStatus.COMPLETED, completed.getEnrollmentStatus());
        assertThrows(IllegalStateException.class, completed::complete);
        assertThrows(IllegalStateException.class, completed::drop);
    }

    private Enrollment enrollment() {
        return new Enrollment("E001", student, course, LocalDate.of(2026, 11, 23), EnrollmentStatus.ACTIVE);
    }
}

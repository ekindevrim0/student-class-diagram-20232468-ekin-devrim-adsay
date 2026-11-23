package edu.university.studentmanagement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StudentManagementServiceTest {

    private static final LocalDate ENROLLMENT_DATE = LocalDate.of(2026, 11, 23);

    private StudentManagementService service;

    @BeforeEach
    void setUp() {
        service = new StudentManagementService();
    }

    @Test
    void registersStudentSuccessfully() {
        Student student = service.registerStudent(
                "20232468",
                "Ekin Devrim",
                "Adsay",
                "ekin.devrim.adsay@university.edu",
                "Software Engineering");

        assertEquals("20232468", student.getStudentId());
        assertEquals("Ekin Devrim Adsay", student.getFullName());
        assertEquals(1, service.listStudents().size());
        assertEquals(student, service.listStudents().get(0));
    }

    @Test
    void addsCourseSuccessfully() {
        Course course = service.addCourse("SE201", "Object-Oriented Design", 4, 30);

        assertEquals("SE201", course.getCourseCode());
        assertEquals("Object-Oriented Design", course.getCourseName());
        assertEquals(1, service.listCourses().size());
        assertEquals(course, service.listCourses().get(0));
    }

    @Test
    void enrollsStudentInCourse() {
        registerEkin();
        service.addCourse("SE201", "Object-Oriented Design", 4, 30);

        Enrollment enrollment = service.enrollStudent("20232468", "SE201", ENROLLMENT_DATE);

        assertEquals("E001", enrollment.getEnrollmentId());
        assertEquals(EnrollmentStatus.ACTIVE, enrollment.getEnrollmentStatus());
        assertEquals("20232468", enrollment.getStudent().getStudentId());
        assertEquals("SE201", enrollment.getCourse().getCourseCode());
        assertEquals(ENROLLMENT_DATE, enrollment.getEnrollmentDate());
        assertEquals(1, service.listEnrollments().size());
    }

    @Test
    void preventsDuplicateStudentRegistration() {
        registerEkin();

        IllegalStateException error = assertThrows(IllegalStateException.class, () -> service.registerStudent(
                "20232468",
                "Ekin Devrim",
                "Adsay",
                "ekin.devrim.adsay@university.edu",
                "Software Engineering"));

        assertTrue(error.getMessage().contains("20232468"));
        assertEquals(1, service.listStudents().size());
    }

    @Test
    void preventsDuplicateCourseRegistration() {
        service.addCourse("se201", "Object-Oriented Design", 4, 30);

        IllegalStateException error = assertThrows(IllegalStateException.class, () ->
                service.addCourse("SE201", "Another Design Course", 3, 20));

        assertTrue(error.getMessage().contains("SE201"));
        assertEquals(1, service.listCourses().size());
    }

    @Test
    void preventsDuplicateEnrollment() {
        registerEkin();
        service.addCourse("SE201", "Object-Oriented Design", 4, 30);
        service.enrollStudent("20232468", "SE201", ENROLLMENT_DATE);

        assertThrows(IllegalStateException.class, () ->
                service.enrollStudent("20232468", "se201", ENROLLMENT_DATE));
        assertEquals(1, service.listEnrollments().size());
    }

    @Test
    void preventsEnrollmentWhenCourseIsFull() {
        registerEkin();
        registerAyse();
        service.addCourse("SE210", "Software Requirements", 3, 1);
        service.enrollStudent("20232468", "SE210", ENROLLMENT_DATE);

        IllegalStateException error = assertThrows(IllegalStateException.class, () ->
                service.enrollStudent("20231001", "SE210", ENROLLMENT_DATE));

        assertTrue(error.getMessage().contains("full"));
        assertEquals(1, service.listEnrollments().size());
    }

    @Test
    void rejectsInvalidStudentInformation() {
        assertThrows(IllegalArgumentException.class, () -> service.registerStudent(
                "", "Ekin", "Adsay", "ekin@university.edu", "Software Engineering"));
        assertThrows(IllegalArgumentException.class, () -> service.registerStudent(
                "20232468", "", "Adsay", "ekin@university.edu", "Software Engineering"));
        assertThrows(IllegalArgumentException.class, () -> service.registerStudent(
                "20232468", "Ekin", "Adsay", "not-an-email", "Software Engineering"));
        assertThrows(IllegalArgumentException.class, () -> service.registerStudent(
                "20232468", "Ekin", "Adsay", "ekin@university.edu", " "));
        assertTrue(service.listStudents().isEmpty());
    }

    @Test
    void rejectsInvalidCourseInformation() {
        assertThrows(IllegalArgumentException.class, () ->
                service.addCourse("", "Object-Oriented Design", 4, 30));
        assertThrows(IllegalArgumentException.class, () ->
                service.addCourse("SE201", " ", 4, 30));
        assertThrows(IllegalArgumentException.class, () ->
                service.addCourse("SE201", "Object-Oriented Design", 0, 30));
        assertThrows(IllegalArgumentException.class, () ->
                service.addCourse("SE201", "Object-Oriented Design", 4, -1));
        assertTrue(service.listCourses().isEmpty());
    }

    @Test
    void dropsEnrollmentAndAllowsTheSeatToBeUsedAgain() {
        registerEkin();
        registerAyse();
        service.addCourse("SE210", "Software Requirements", 3, 1);
        Enrollment enrollment = service.enrollStudent("20232468", "SE210", ENROLLMENT_DATE);

        Enrollment dropped = service.dropEnrollment(enrollment.getEnrollmentId());

        assertEquals(EnrollmentStatus.DROPPED, dropped.getEnrollmentStatus());
        Enrollment replacement = service.enrollStudent("20231001", "SE210", ENROLLMENT_DATE);
        assertEquals(EnrollmentStatus.ACTIVE, replacement.getEnrollmentStatus());
        assertEquals(2, service.listEnrollments().size());
    }

    @Test
    void allowsTheSameStudentToEnrollAgainAfterDropping() {
        registerEkin();
        service.addCourse("SE201", "Object-Oriented Design", 4, 30);
        Enrollment first = service.enrollStudent("20232468", "SE201", ENROLLMENT_DATE);
        service.dropEnrollment(first.getEnrollmentId());

        Enrollment second = service.enrollStudent("20232468", "SE201", ENROLLMENT_DATE);

        assertEquals(EnrollmentStatus.ACTIVE, second.getEnrollmentStatus());
        assertEquals("E002", second.getEnrollmentId());
    }

    @Test
    void completedEnrollmentDoesNotUseASeatButBlocksASecondEnrollment() {
        registerEkin();
        registerAyse();
        service.addCourse("SE210", "Software Requirements", 3, 1);
        Enrollment first = service.enrollStudent("20232468", "SE210", ENROLLMENT_DATE);
        first.complete();

        assertThrows(IllegalStateException.class, () ->
                service.enrollStudent("20232468", "SE210", ENROLLMENT_DATE));
        Enrollment second = service.enrollStudent("20231001", "SE210", ENROLLMENT_DATE);
        assertEquals(EnrollmentStatus.ACTIVE, second.getEnrollmentStatus());
    }

    @Test
    void rejectsEnrollmentWhenTheStudentOrCourseIsUnknown() {
        registerEkin();
        service.addCourse("SE201", "Object-Oriented Design", 4, 30);

        assertThrows(IllegalArgumentException.class, () ->
                service.enrollStudent("20239999", "SE201", ENROLLMENT_DATE));
        assertThrows(IllegalArgumentException.class, () ->
                service.enrollStudent("20232468", "CS999", ENROLLMENT_DATE));
        assertTrue(service.listEnrollments().isEmpty());
    }

    private void registerEkin() {
        service.registerStudent(
                "20232468",
                "Ekin Devrim",
                "Adsay",
                "ekin.devrim.adsay@university.edu",
                "Software Engineering");
    }

    private void registerAyse() {
        service.registerStudent(
                "20231001",
                "Ayse",
                "Yilmaz",
                "ayse.yilmaz@university.edu",
                "Computer Engineering");
    }
}

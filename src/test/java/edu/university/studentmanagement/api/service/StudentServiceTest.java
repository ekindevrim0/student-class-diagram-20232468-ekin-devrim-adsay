package edu.university.studentmanagement.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.university.studentmanagement.Student;
import edu.university.studentmanagement.api.dto.StudentRequest;
import edu.university.studentmanagement.api.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StudentServiceTest {

    private StudentService studentService;

    @BeforeEach
    void setUp() {
        studentService = new StudentService(new StudentRepository());
    }

    @Test
    void createsAndFindsStudent() {
        Student created = studentService.createStudent(ekinRequest());

        assertEquals("20232468", created.getStudentId());
        assertEquals("Ekin Devrim Adsay", studentService.getStudent("20232468").getFullName());
        assertEquals(1, studentService.getAllStudents().size());
    }

    @Test
    void rejectsDuplicateStudentId() {
        studentService.createStudent(ekinRequest());

        assertThrows(DuplicateStudentException.class, () -> studentService.createStudent(ekinRequest()));
        assertEquals(1, studentService.getAllStudents().size());
    }

    @Test
    void rejectsInvalidStudentDataWithoutStoringIt() {
        StudentRequest invalidEmail =
                new StudentRequest("20232468", "Ekin Devrim", "Adsay", "not-an-email", "Software Engineering");

        assertThrows(IllegalArgumentException.class, () -> studentService.createStudent(invalidEmail));
        assertTrue(studentService.getAllStudents().isEmpty());
    }

    @Test
    void rejectsMalformedStudentIds() {
        assertThrows(IllegalArgumentException.class, () -> studentService.getStudent("ab"));
        assertThrows(IllegalArgumentException.class,
                () -> studentService.updateStudent("2023_2468", requestWithoutId("Software Engineering")));
        assertThrows(IllegalArgumentException.class, () -> studentService.deleteStudent(" "));
    }

    @Test
    void reportsUnknownStudents() {
        assertThrows(StudentNotFoundException.class, () -> studentService.getStudent("20239999"));
        assertThrows(StudentNotFoundException.class,
                () -> studentService.updateStudent("20239999", requestWithoutId("Software Engineering")));
        assertThrows(StudentNotFoundException.class, () -> studentService.deleteStudent("20239999"));
    }

    @Test
    void updatesEveryFieldExceptTheStudentId() {
        studentService.createStudent(ekinRequest());

        Student updated = studentService.updateStudent("20232468", requestWithoutId("Computer Engineering"));

        assertEquals("20232468", updated.getStudentId());
        assertEquals("Computer Engineering", studentService.getStudent("20232468").getMajor());
    }

    @Test
    void rejectsUpdateWhenBodyIdDoesNotMatchTheUrl() {
        studentService.createStudent(ekinRequest());
        StudentRequest otherId = new StudentRequest(
                "20231001", "Ekin Devrim", "Adsay", "ekin.devrim.adsay@university.edu", "Computer Engineering");

        assertThrows(IllegalArgumentException.class, () -> studentService.updateStudent("20232468", otherId));
        assertEquals("Software Engineering", studentService.getStudent("20232468").getMajor());
    }

    @Test
    void deletesStudent() {
        studentService.createStudent(ekinRequest());

        studentService.deleteStudent("20232468");

        assertTrue(studentService.getAllStudents().isEmpty());
        assertThrows(StudentNotFoundException.class, () -> studentService.getStudent("20232468"));
    }

    private static StudentRequest ekinRequest() {
        return new StudentRequest(
                "20232468", "Ekin Devrim", "Adsay", "ekin.devrim.adsay@university.edu", "Software Engineering");
    }

    private static StudentRequest requestWithoutId(String major) {
        return new StudentRequest(null, "Ekin Devrim", "Adsay", "ekin.devrim.adsay@university.edu", major);
    }
}

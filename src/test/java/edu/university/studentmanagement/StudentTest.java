package edu.university.studentmanagement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class StudentTest {

    @Test
    void storesTrimmedStudentInformation() {
        Student student = new Student(
                " 20232468 ",
                " Ekin Devrim ",
                " Adsay ",
                " Ekin.Devrim.Adsay@University.edu ",
                " Software Engineering ");

        assertEquals("20232468", student.getStudentId());
        assertEquals("Ekin Devrim", student.getFirstName());
        assertEquals("Adsay", student.getLastName());
        assertEquals("Ekin Devrim Adsay", student.getFullName());
        assertEquals("ekin.devrim.adsay@university.edu", student.getEmail());
        assertEquals("Software Engineering", student.getMajor());
        assertTrue(student.toString().contains("20232468"));
    }

    @Test
    void rejectsInvalidStudentInformation() {
        assertThrows(IllegalArgumentException.class, () ->
                new Student(" ", "Ekin", "Adsay", "ekin@university.edu", "Software Engineering"));
        assertThrows(IllegalArgumentException.class, () ->
                new Student("12", "Ekin", "Adsay", "ekin@university.edu", "Software Engineering"));
        assertThrows(IllegalArgumentException.class, () ->
                new Student("20232468", " ", "Adsay", "ekin@university.edu", "Software Engineering"));
        assertThrows(IllegalArgumentException.class, () ->
                new Student("20232468", "Ekin", "Adsay", "not-an-email", "Software Engineering"));
        assertThrows(IllegalArgumentException.class, () ->
                new Student("20232468", "Ekin", "Adsay", "ekin@university.edu", " "));
    }
}

package edu.university.studentmanagement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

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

    @Test
    void createsValidStudent() {
        Student student = validStudent();

        assertEquals("20232468", student.getStudentId());
        assertEquals("Ekin", student.getFirstName());
        assertEquals("Adsay", student.getLastName());
        assertEquals("ekin.devrim.adsay@university.edu", student.getEmail());
        assertEquals("Software Engineering", student.getMajor());
    }

    @Test
    void acceptsStudentIdAtLengthBoundaries() {
        Student shortest = new Student("AB12", "Ekin", "Adsay", "ekin@university.edu", "Software Engineering");
        Student longest = new Student("A" + "1".repeat(19), "Ekin", "Adsay", "ekin@university.edu", "Software Engineering");
        Student hyphenated = new Student("SE-101", "Ekin", "Adsay", "ekin@university.edu", "Software Engineering");

        assertEquals("AB12", shortest.getStudentId());
        assertEquals(20, longest.getStudentId().length());
        assertEquals("SE-101", hyphenated.getStudentId());
    }

    @Test
    void rejectsInvalidStudentId() {
        assertRejected("Student ID", () -> student("12", "Ekin", "Adsay", "ekin@university.edu", "Software Engineering"));
        assertRejected("Student ID", () -> student("A" + "1".repeat(20), "Ekin", "Adsay", "ekin@university.edu", "Software Engineering"));
        assertRejected("Student ID", () -> student("2023 2468", "Ekin", "Adsay", "ekin@university.edu", "Software Engineering"));
        assertRejected("Student ID", () -> student("2023_2468", "Ekin", "Adsay", "ekin@university.edu", "Software Engineering"));
    }

    @Test
    void trimsStudentId() {
        Student student = student("  20232468  ", "Ekin", "Adsay", "ekin@university.edu", "Software Engineering");

        assertEquals("20232468", student.getStudentId());
    }

    @Test
    void acceptsNamesWithSpacesApostrophesAndHyphens() {
        Student student = student("20232468", "Ekin Devrim", "O'Brien-Adsay", "ekin@university.edu", "Software Engineering");

        assertEquals("Ekin Devrim", student.getFirstName());
        assertEquals("O'Brien-Adsay", student.getLastName());
    }

    @Test
    void rejectsInvalidFirstAndLastNames() {
        String tooLong = "A" + "b".repeat(50);

        assertRejected("First name", () -> student("20232468", "1Ekin", "Adsay", "ekin@university.edu", "Software Engineering"));
        assertRejected("First name", () -> student("20232468", "-Ekin", "Adsay", "ekin@university.edu", "Software Engineering"));
        assertRejected("First name", () -> student("20232468", tooLong, "Adsay", "ekin@university.edu", "Software Engineering"));
        assertRejected("Last name", () -> student("20232468", "Ekin", "2Adsay", "ekin@university.edu", "Software Engineering"));
        assertRejected("Last name", () -> student("20232468", "Ekin", tooLong, "ekin@university.edu", "Software Engineering"));
    }

    @Test
    void trimsFirstAndLastNames() {
        Student student = student("20232468", "  Ekin Devrim  ", "  Adsay  ", "ekin@university.edu", "Software Engineering");

        assertEquals("Ekin Devrim", student.getFirstName());
        assertEquals("Adsay", student.getLastName());
    }

    @Test
    void rejectsInvalidEmail() {
        assertRejected("Email", () -> student("20232468", "Ekin", "Adsay", "not-an-email", "Software Engineering"));
        assertRejected("Email", () -> student("20232468", "Ekin", "Adsay", "ekin@", "Software Engineering"));
        assertRejected("Email", () -> student("20232468", "Ekin", "Adsay", "ekin@university", "Software Engineering"));
        assertRejected("Email", () -> student("20232468", "Ekin", "Adsay", "@university.edu", "Software Engineering"));
    }

    @Test
    void trimsAndLowercasesEmail() {
        Student student = student(
                "20232468", "Ekin", "Adsay", "  Ekin.Devrim.Adsay@University.EDU  ", "Software Engineering");

        assertEquals("ekin.devrim.adsay@university.edu", student.getEmail());
    }

    @Test
    void acceptsAndTrimsMajor() {
        Student student = student("20232468", "Ekin", "Adsay", "ekin@university.edu", "  Software Engineering  ");

        assertEquals("Software Engineering", student.getMajor());
        assertEquals("SE", student("20231001", "Ayse", "Yilmaz", "ayse@university.edu", "SE").getMajor());
    }

    @Test
    void rejectsInvalidMajor() {
        assertRejected("Major", () -> student("20232468", "Ekin", "Adsay", "ekin@university.edu", "A"));
        assertRejected("Major", () -> student("20232468", "Ekin", "Adsay", "ekin@university.edu", "12"));
        assertRejected("Major", () -> student("20232468", "Ekin", "Adsay", "ekin@university.edu", "A" + "b".repeat(80)));
    }

    @Test
    void rejectsNullValues() {
        assertRejected("Student ID", () -> student(null, "Ekin", "Adsay", "ekin@university.edu", "Software Engineering"));
        assertRejected("First name", () -> student("20232468", null, "Adsay", "ekin@university.edu", "Software Engineering"));
        assertRejected("Last name", () -> student("20232468", "Ekin", null, "ekin@university.edu", "Software Engineering"));
        assertRejected("Email", () -> student("20232468", "Ekin", "Adsay", null, "Software Engineering"));
        assertRejected("Major", () -> student("20232468", "Ekin", "Adsay", "ekin@university.edu", null));
    }

    @Test
    void rejectsEmptyValues() {
        assertRejected("Student ID", () -> student("", "Ekin", "Adsay", "ekin@university.edu", "Software Engineering"));
        assertRejected("Student ID", () -> student("   ", "Ekin", "Adsay", "ekin@university.edu", "Software Engineering"));
        assertRejected("First name", () -> student("20232468", "", "Adsay", "ekin@university.edu", "Software Engineering"));
        assertRejected("First name", () -> student("20232468", "   ", "Adsay", "ekin@university.edu", "Software Engineering"));
        assertRejected("Last name", () -> student("20232468", "Ekin", "", "ekin@university.edu", "Software Engineering"));
        assertRejected("Last name", () -> student("20232468", "Ekin", "   ", "ekin@university.edu", "Software Engineering"));
        assertRejected("Email", () -> student("20232468", "Ekin", "Adsay", "", "Software Engineering"));
        assertRejected("Email", () -> student("20232468", "Ekin", "Adsay", "   ", "Software Engineering"));
        assertRejected("Major", () -> student("20232468", "Ekin", "Adsay", "ekin@university.edu", ""));
        assertRejected("Major", () -> student("20232468", "Ekin", "Adsay", "ekin@university.edu", "   "));
    }

    @Test
    void buildsFullNameFromFirstAndLastName() {
        Student student = student("20232468", "Ekin Devrim", "Adsay", "ekin@university.edu", "Software Engineering");

        assertEquals("Ekin Devrim Adsay", student.getFullName());
    }

    @Test
    void treatsStudentsWithTheSameIdAsEqual() {
        Student first = validStudent();
        Student sameId = student("20232468", "Ayse", "Yilmaz", "ayse@university.edu", "Computer Engineering");
        Student otherId = student("20231001", "Ekin", "Adsay", "ekin@university.edu", "Software Engineering");

        assertEquals(first, first);
        assertEquals(first, sameId);
        assertFalse(first.equals(otherId));
        assertFalse(first.equals(null));
        assertFalse(first.equals("20232468"));
    }

    @Test
    void usesStudentIdForHashCode() {
        Student first = validStudent();
        Student sameId = student("20232468", "Ayse", "Yilmaz", "ayse@university.edu", "Computer Engineering");

        assertEquals(first.hashCode(), sameId.hashCode());
        assertEquals("20232468".hashCode(), first.hashCode());
    }

    private static Student validStudent() {
        return student("20232468", "Ekin", "Adsay", "ekin.devrim.adsay@university.edu", "Software Engineering");
    }

    private static Student student(String studentId, String firstName, String lastName, String email, String major) {
        return new Student(studentId, firstName, lastName, email, major);
    }

    private static void assertRejected(String fieldLabel, Executable executable) {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, executable);
        assertTrue(error.getMessage().contains(fieldLabel), error.getMessage());
    }
}

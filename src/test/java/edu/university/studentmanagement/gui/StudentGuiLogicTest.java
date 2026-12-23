package edu.university.studentmanagement.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.university.studentmanagement.api.dto.StudentResponse;
import java.util.List;
import org.junit.jupiter.api.Test;

class StudentGuiLogicTest {

    private final StudentResponse ekin = new StudentResponse(
            "20232468", "Ekin Devrim", "Adsay", "Ekin Devrim Adsay",
            "ekin.devrim.adsay@university.edu", "Software Engineering");
    private final StudentResponse ayse = new StudentResponse(
            "20231001", "Ayse", "Yilmaz", "Ayse Yilmaz",
            "ayse.yilmaz@university.edu", "Computer Engineering");

    @Test
    void tableModelShowsEveryStudentField() {
        StudentTableModel model = new StudentTableModel();
        model.setStudents(List.of(ekin, ayse));

        assertEquals(2, model.getRowCount());
        assertEquals(5, model.getColumnCount());
        assertEquals("Student ID", model.getColumnName(0));
        assertEquals("20232468", model.getValueAt(0, 0));
        assertEquals("ekin.devrim.adsay@university.edu", model.getValueAt(0, 3));
        assertEquals("Computer Engineering", model.getValueAt(1, 4));
        assertEquals(1, model.indexOfStudentId("20231001"));
        assertEquals(-1, model.indexOfStudentId("20239999"));
    }

    @Test
    void searchMatchesIdOrNameWithoutChangingTheSourceList() {
        List<StudentResponse> students = List.of(ekin, ayse);

        assertEquals(List.of(ekin), StudentSearch.filter(students, "20232468"));
        assertEquals(List.of(ayse), StudentSearch.filter(students, "yilmaz"));
        assertEquals(List.of(ekin), StudentSearch.filter(students, "Ekin Devrim"));
        assertEquals(2, StudentSearch.filter(students, "  ").size());
        assertTrue(StudentSearch.filter(students, "nobody").isEmpty());
        assertEquals(2, students.size());
    }

    @Test
    void formValidatorReportsEveryMissingField() {
        List<String> missing = StudentFormValidator.missingFields(" ", "", null, "  ", "");

        assertEquals(List.of("Student ID", "First name", "Last name", "Email", "Major"), missing);
        assertTrue(StudentFormValidator.missingFields(
                "20232468", "Ekin", "Adsay", "ekin@university.edu", "Software Engineering").isEmpty());
    }
}

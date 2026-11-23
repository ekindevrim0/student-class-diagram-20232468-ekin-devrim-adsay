package edu.university.studentmanagement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CourseTest {

    @Test
    void storesAValidCourseAndNormalizesTheCode() {
        Course course = new Course(" se201 ", " Object-Oriented Design ", 4, 30);

        assertEquals("SE201", course.getCourseCode());
        assertEquals("Object-Oriented Design", course.getCourseName());
        assertEquals(4, course.getCredits());
        assertEquals(30, course.getCapacity());
        assertTrue(course.toString().contains("SE201"));
    }

    @Test
    void rejectsInvalidCourseInformation() {
        assertThrows(IllegalArgumentException.class, () ->
                new Course(" ", "Object-Oriented Design", 4, 30));
        assertThrows(IllegalArgumentException.class, () ->
                new Course("SE21", "Object-Oriented Design", 4, 30));
        assertThrows(IllegalArgumentException.class, () ->
                new Course("SE201", " ", 4, 30));
        assertThrows(IllegalArgumentException.class, () ->
                new Course("SE201", "Object-Oriented Design", 0, 30));
        assertThrows(IllegalArgumentException.class, () ->
                new Course("SE201", "Object-Oriented Design", 4, 0));
    }
}

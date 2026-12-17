package edu.university.studentmanagement.api.repository;

import edu.university.studentmanagement.Student;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/**
 * In-memory data store for students, kept in the order they were added.
 * The data is lost when the application stops. The methods are synchronized because
 * the web server handles requests on several threads.
 */
@Repository
public class StudentRepository {

    private final Map<String, Student> students = new LinkedHashMap<>();

    public synchronized List<Student> findAll() {
        return List.copyOf(students.values());
    }

    public synchronized Optional<Student> findById(String studentId) {
        return Optional.ofNullable(students.get(studentId));
    }

    /**
     * Stores a new student.
     *
     * @return {@code false}, without storing anything, when the student ID is already in use
     */
    public synchronized boolean insert(Student student) {
        return students.putIfAbsent(student.getStudentId(), student) == null;
    }

    /**
     * Replaces the stored student that has the same student ID.
     *
     * @return {@code false}, without storing anything, when no student has that ID
     */
    public synchronized boolean update(Student student) {
        return students.replace(student.getStudentId(), student) != null;
    }

    /**
     * Removes the student with the given ID.
     *
     * @return {@code false} when no student has that ID
     */
    public synchronized boolean deleteById(String studentId) {
        return students.remove(studentId) != null;
    }

    public synchronized void deleteAll() {
        students.clear();
    }
}

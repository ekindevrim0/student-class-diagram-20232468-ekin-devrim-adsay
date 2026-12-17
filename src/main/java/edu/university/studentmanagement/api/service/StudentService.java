package edu.university.studentmanagement.api.service;

import edu.university.studentmanagement.Student;
import edu.university.studentmanagement.api.dto.StudentRequest;
import edu.university.studentmanagement.api.repository.StudentRepository;
import java.util.List;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;

/**
 * Business rules for the student API. Field values are validated by the {@link Student} constructor.
 */
@Service
public class StudentService {

    // Must stay the same as the student ID format that Student accepts.
    private static final Pattern STUDENT_ID_FORMAT = Pattern.compile("[A-Za-z0-9-]{4,20}");

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public Student getStudent(String studentId) {
        String id = requireValidStudentId(studentId);
        return studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
    }

    public Student createStudent(StudentRequest request) {
        Student student = toStudent(request.studentId(), request);
        if (!studentRepository.insert(student)) {
            throw new DuplicateStudentException(student.getStudentId());
        }
        return student;
    }

    /**
     * Replaces every field of an existing student except the student ID.
     */
    public Student updateStudent(String studentId, StudentRequest request) {
        String id = requireValidStudentId(studentId);
        if (request.studentId() != null && !request.studentId().trim().equals(id)) {
            throw new IllegalArgumentException("Student ID in the request body must match the ID in the URL.");
        }
        Student student = toStudent(id, request);
        if (!studentRepository.update(student)) {
            throw new StudentNotFoundException(id);
        }
        return student;
    }

    public void deleteStudent(String studentId) {
        String id = requireValidStudentId(studentId);
        if (!studentRepository.deleteById(id)) {
            throw new StudentNotFoundException(id);
        }
    }

    private static Student toStudent(String studentId, StudentRequest request) {
        return new Student(studentId, request.firstName(), request.lastName(), request.email(), request.major());
    }

    private static String requireValidStudentId(String studentId) {
        String id = studentId == null ? "" : studentId.trim();
        if (!STUDENT_ID_FORMAT.matcher(id).matches()) {
            throw new IllegalArgumentException("Student ID must be 4 to 20 letters, digits, or hyphens.");
        }
        return id;
    }
}

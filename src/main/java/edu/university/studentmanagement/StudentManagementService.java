package edu.university.studentmanagement;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Registers students and courses and applies the enrollment rules.
 */
public class StudentManagementService {

    private final Map<String, Student> students = new LinkedHashMap<>();
    private final Map<String, Course> courses = new LinkedHashMap<>();
    private final Map<String, Enrollment> enrollments = new LinkedHashMap<>();
    private int nextEnrollmentNumber = 1;

    /**
     * Registers a new student. The student ID must not already be in use.
     */
    public Student registerStudent(
            String studentId,
            String firstName,
            String lastName,
            String email,
            String major) {
        Student student = new Student(studentId, firstName, lastName, email, major);
        if (students.containsKey(student.getStudentId())) {
            throw new IllegalStateException("Student is already registered: " + student.getStudentId());
        }
        students.put(student.getStudentId(), student);
        return student;
    }

    /**
     * Adds a new course. The course code must not already be in use.
     */
    public Course addCourse(String courseCode, String courseName, int credits, int capacity) {
        Course course = new Course(courseCode, courseName, credits, capacity);
        if (courses.containsKey(course.getCourseCode())) {
            throw new IllegalStateException("Course is already registered: " + course.getCourseCode());
        }
        courses.put(course.getCourseCode(), course);
        return course;
    }

    /**
     * Enrolls a registered student in a registered course.
     * A second enrollment is rejected when an earlier one is still active or completed.
     * A dropped enrollment does not block a later enrollment and does not use a seat.
     */
    public Enrollment enrollStudent(String studentId, String courseCode, LocalDate enrollmentDate) {
        Student student = findStudent(studentId);
        Course course = findCourse(courseCode);
        if (enrollmentDate == null) {
            throw new IllegalArgumentException("Enrollment date is required.");
        }
        if (hasBlockingEnrollment(student, course)) {
            throw new IllegalStateException(
                    "Student " + student.getStudentId() + " is already enrolled in " + course.getCourseCode() + ".");
        }
        if (countActiveEnrollments(course) >= course.getCapacity()) {
            throw new IllegalStateException("Course " + course.getCourseCode() + " is full.");
        }

        String enrollmentId = String.format(Locale.ROOT, "E%03d", nextEnrollmentNumber);
        nextEnrollmentNumber++;
        Enrollment enrollment = new Enrollment(
                enrollmentId,
                student,
                course,
                enrollmentDate,
                EnrollmentStatus.ACTIVE);
        enrollments.put(enrollmentId, enrollment);
        return enrollment;
    }

    /**
     * Drops an existing active enrollment and frees its seat.
     */
    public Enrollment dropEnrollment(String enrollmentId) {
        String id = requireText(enrollmentId, "Enrollment ID");
        Enrollment enrollment = enrollments.get(id);
        if (enrollment == null) {
            throw new IllegalArgumentException("Enrollment does not exist: " + id);
        }
        enrollment.drop();
        return enrollment;
    }

    public List<Student> listStudents() {
        return List.copyOf(students.values());
    }

    public List<Course> listCourses() {
        return List.copyOf(courses.values());
    }

    public List<Enrollment> listEnrollments() {
        return List.copyOf(enrollments.values());
    }

    private Student findStudent(String studentId) {
        String id = requireText(studentId, "Student ID");
        Student student = students.get(id);
        if (student == null) {
            throw new IllegalArgumentException("Student is not registered: " + id);
        }
        return student;
    }

    private Course findCourse(String courseCode) {
        String code = requireText(courseCode, "Course code").toUpperCase(Locale.ROOT);
        Course course = courses.get(code);
        if (course == null) {
            throw new IllegalArgumentException("Course is not registered: " + code);
        }
        return course;
    }

    private boolean hasBlockingEnrollment(Student student, Course course) {
        for (Enrollment existing : enrollments.values()) {
            boolean samePair = existing.getStudent().getStudentId().equals(student.getStudentId())
                    && existing.getCourse().getCourseCode().equals(course.getCourseCode());
            if (samePair && existing.getEnrollmentStatus() != EnrollmentStatus.DROPPED) {
                return true;
            }
        }
        return false;
    }

    private int countActiveEnrollments(Course course) {
        int activeCount = 0;
        for (Enrollment existing : enrollments.values()) {
            boolean sameCourse = existing.getCourse().getCourseCode().equals(course.getCourseCode());
            if (sameCourse && existing.getEnrollmentStatus() == EnrollmentStatus.ACTIVE) {
                activeCount++;
            }
        }
        return activeCount;
    }

    private static String requireText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        return value.trim();
    }
}

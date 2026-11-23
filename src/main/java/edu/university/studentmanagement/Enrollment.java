package edu.university.studentmanagement;

import java.time.LocalDate;

/**
 * Association between one student and one course.
 */
public class Enrollment {

    private final String enrollmentId;
    private final Student student;
    private final Course course;
    private final LocalDate enrollmentDate;
    private EnrollmentStatus enrollmentStatus;

    /**
     * Creates an enrollment that links one student with one course.
     *
     * @param enrollmentId     unique enrollment identifier
     * @param student          student who is joining the course
     * @param course           course being joined
     * @param enrollmentDate   date the enrollment was recorded
     * @param enrollmentStatus initial lifecycle state
     */
    public Enrollment(
            String enrollmentId,
            Student student,
            Course course,
            LocalDate enrollmentDate,
            EnrollmentStatus enrollmentStatus) {
        this.enrollmentId = validateEnrollmentId(enrollmentId);
        this.student = requireStudent(student);
        this.course = requireCourse(course);
        this.enrollmentDate = requireDate(enrollmentDate);
        this.enrollmentStatus = requireStatus(enrollmentStatus);
    }

    public String getEnrollmentId() {
        return enrollmentId;
    }

    public Student getStudent() {
        return student;
    }

    public Course getCourse() {
        return course;
    }

    public LocalDate getEnrollmentDate() {
        return enrollmentDate;
    }

    public EnrollmentStatus getEnrollmentStatus() {
        return enrollmentStatus;
    }

    /**
     * Marks an active enrollment as dropped.
     */
    public void drop() {
        if (enrollmentStatus != EnrollmentStatus.ACTIVE) {
            throw new IllegalStateException("Only an active enrollment can be dropped.");
        }
        enrollmentStatus = EnrollmentStatus.DROPPED;
    }

    /**
     * Marks an active enrollment as completed.
     */
    public void complete() {
        if (enrollmentStatus != EnrollmentStatus.ACTIVE) {
            throw new IllegalStateException("Only an active enrollment can be completed.");
        }
        enrollmentStatus = EnrollmentStatus.COMPLETED;
    }

    @Override
    public String toString() {
        return "Enrollment{enrollmentId='" + enrollmentId
                + "', studentId='" + student.getStudentId()
                + "', courseCode='" + course.getCourseCode()
                + "', enrollmentDate=" + enrollmentDate
                + ", enrollmentStatus=" + enrollmentStatus + "}";
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Enrollment enrollment)) {
            return false;
        }
        return enrollmentId.equals(enrollment.enrollmentId);
    }

    @Override
    public int hashCode() {
        return enrollmentId.hashCode();
    }

    private static String validateEnrollmentId(String enrollmentId) {
        String value = requireText(enrollmentId, "Enrollment ID");
        if (!value.matches("[A-Za-z0-9-]+")) {
            throw new IllegalArgumentException("Enrollment ID must contain only letters, digits, or hyphens.");
        }
        return value;
    }

    private static Student requireStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student is required.");
        }
        return student;
    }

    private static Course requireCourse(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course is required.");
        }
        return course;
    }

    private static LocalDate requireDate(LocalDate enrollmentDate) {
        if (enrollmentDate == null) {
            throw new IllegalArgumentException("Enrollment date is required.");
        }
        return enrollmentDate;
    }

    private static EnrollmentStatus requireStatus(EnrollmentStatus enrollmentStatus) {
        if (enrollmentStatus == null) {
            throw new IllegalArgumentException("Enrollment status is required.");
        }
        return enrollmentStatus;
    }

    private static String requireText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        return value.trim();
    }
}

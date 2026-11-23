package edu.university.studentmanagement;

import java.time.LocalDate;
import java.util.List;

/**
 * Console demonstration of student registration, courses, and enrollments.
 */
public class Main {

    private Main() {
    }

    public static void main(String[] args) {
        StudentManagementService service = new StudentManagementService();
        LocalDate enrollmentDate = LocalDate.of(2026, 11, 23);

        service.registerStudent(
                "20232468",
                "Ekin Devrim",
                "Adsay",
                "ekin.devrim.adsay@university.edu",
                "Software Engineering");
        service.registerStudent(
                "20231001",
                "Ayse",
                "Yilmaz",
                "ayse.yilmaz@university.edu",
                "Computer Engineering");
        service.registerStudent(
                "20231002",
                "Mehmet",
                "Kaya",
                "mehmet.kaya@university.edu",
                "Information Systems");

        service.addCourse("SE201", "Object-Oriented Design", 4, 30);
        service.addCourse("SE210", "Software Requirements", 3, 25);
        service.addCourse("CS101", "Programming Fundamentals", 4, 40);

        service.enrollStudent("20232468", "SE201", enrollmentDate);
        service.enrollStudent("20232468", "SE210", enrollmentDate);
        service.enrollStudent("20231001", "SE201", enrollmentDate);
        service.enrollStudent("20231002", "CS101", enrollmentDate);
        Enrollment dropped = service.enrollStudent("20231001", "CS101", enrollmentDate);
        service.dropEnrollment(dropped.getEnrollmentId());

        System.out.println("Student Management System");
        System.out.println("Ekin Devrim Adsay - 20232468");
        System.out.println();
        printStudents(service.listStudents());
        printCourses(service.listCourses());
        printEnrollments(service.listEnrollments());
    }

    private static void printStudents(List<Student> students) {
        System.out.println("Registered students");
        System.out.println("-------------------");
        for (Student student : students) {
            System.out.printf("%-10s %-20s %-24s %s%n",
                    student.getStudentId(),
                    student.getFullName(),
                    student.getMajor(),
                    student.getEmail());
        }
        System.out.println();
    }

    private static void printCourses(List<Course> courses) {
        System.out.println("Courses");
        System.out.println("-------");
        for (Course course : courses) {
            System.out.printf("%-6s %-28s %d credits, capacity %d%n",
                    course.getCourseCode(),
                    course.getCourseName(),
                    course.getCredits(),
                    course.getCapacity());
        }
        System.out.println();
    }

    private static void printEnrollments(List<Enrollment> enrollments) {
        System.out.println("Enrollments");
        System.out.println("-----------");
        for (Enrollment enrollment : enrollments) {
            System.out.printf("%-5s %-10s %-20s %-6s %-28s %s  %s%n",
                    enrollment.getEnrollmentId(),
                    enrollment.getStudent().getStudentId(),
                    enrollment.getStudent().getFullName(),
                    enrollment.getCourse().getCourseCode(),
                    enrollment.getCourse().getCourseName(),
                    enrollment.getEnrollmentDate(),
                    enrollment.getEnrollmentStatus());
        }
    }
}

# Student Management System

**Student name:** Ekin Devrim Adsay  
**Student ID:** 20232468  
**Repository:** https://github.com/ekindevrim0/student-class-diagram-20232468-ekin-devrim-adsay

## Assignment description

The assignment asks for a student class diagram to be mapped to code, with the finished project uploaded to GitHub so the repository link can be shared in the course spreadsheet.

This project is that mapping. It is a small student management system: students are registered, courses are added, and enrollments connect the two. The PlantUML diagram in `docs/student-class-diagram.puml` describes the same classes that the Java source implements.

## Project objectives

- Translate the class diagram into Java classes, fields, methods, and an enumeration.
- Model the many-to-many relationship between students and courses with an enrollment association.
- Keep registration, duplicate, and capacity rules in one service class.
- Show the result with a console program and automated unit tests.

## Programming language

The implementation uses **Java 17**. Java is a natural fit for this assignment because the diagram is made of classes, attributes, operations, and relationships. Each UML class becomes a `.java` file, `EnrollmentStatus` becomes an `enum`, and the associations become fields.

`pom.xml` sets the compiler release to 17, so the source stays on the Java 17 language level. A JDK 17 or any newer JDK can compile it.

## Technologies and resources

- **Java 17** for the application and the class model.
- **Apache Maven** for the standard project layout, compilation, and test run.
- **JUnit 5 (Jupiter)** for the unit tests.
- **PlantUML** for the class diagram source.
- UML class-diagram notation, including association classes, multiplicities, and enumerations.

No external library is used at runtime. JUnit is a test dependency only.

## UML class diagram

The diagram source is [`docs/student-class-diagram.puml`](docs/student-class-diagram.puml). A rendered copy is included below. The source can also be opened in a PlantUML plugin or pasted into the [PlantUML web server](https://www.plantuml.com/plantuml/uml/).

![Student class diagram](docs/student-class-diagram.png)

The diagram contains:

- `Student`, `Course`, `Enrollment`, and `EnrollmentStatus`
- `StudentManagementService`, which applies the business rules
- `Main`, the console demonstration
- The attributes and public operations of each type
- The relationships and multiplicities described below

### Class relationships

`Student` and `Course` have a **many-to-many** relationship. One student can enroll in many courses, and one course can include many students. That relationship is not stored as a list inside `Student` or `Course`. It is realized by the **association class** `Enrollment`.

Each `Enrollment` belongs to exactly one student and exactly one course. It also stores the enrollment date and an `EnrollmentStatus`:

- `ACTIVE` means the student currently holds a seat.
- `DROPPED` means the student left the course. The seat is free, and the student may enroll again.
- `COMPLETED` means the student finished the course. The seat is free, but the student is not enrolled a second time.

`EnrollmentStatus` is an enumeration used only by `Enrollment`.

`StudentManagementService` keeps three collections: students, courses, and enrollments. It is the only class that registers students, adds courses, creates enrollments, drops an enrollment, and returns the lists. `Main` depends on the service and prints the lists. It does not contain business rules.

## Mapping from the diagram to Java

| UML element | Java file |
| --- | --- |
| `Student` | `src/main/java/edu/university/studentmanagement/Student.java` |
| `Course` | `src/main/java/edu/university/studentmanagement/Course.java` |
| `Enrollment` | `src/main/java/edu/university/studentmanagement/Enrollment.java` |
| `EnrollmentStatus` | `src/main/java/edu/university/studentmanagement/EnrollmentStatus.java` |
| `StudentManagementService` | `src/main/java/edu/university/studentmanagement/StudentManagementService.java` |
| `Main` | `src/main/java/edu/university/studentmanagement/Main.java` |

All of these types are in the package `edu.university.studentmanagement`.

## Business rules

- A student ID is unique. Registering the same ID again is rejected.
- A course code is unique. The code is stored in upper case, so `se201` and `SE201` are the same course.
- A student can be enrolled in a course only once while that enrollment is `ACTIVE` or `COMPLETED`.
- After an enrollment is dropped, the same student may enroll in that course again.
- A course accepts a new active enrollment only when the number of active enrollments is below its capacity. Dropped and completed enrollments do not use a seat.
- Invalid field values are rejected before anything is stored.

Invalid values throw `IllegalArgumentException`. Duplicates, a full course, and an illegal status change throw `IllegalStateException`.

Field checks:

- Student ID: 4 to 20 letters, digits, or hyphens.
- Names: required, start with a letter, and may contain letters, spaces, apostrophes, and hyphens.
- Email: a normal `name@domain` address. It is stored in lower case.
- Major and course name: required text that contains letters.
- Course code: 2 to 4 letters followed by 3 digits, such as `SE201`.
- Credits: 1 to 30. Capacity: 1 to 500.

## Project folder structure

```text
student-class-diagram-20232468-ekin-devrim-adsay/
├── pom.xml
├── README.md
├── .gitignore
├── docs/
│   ├── student-class-diagram.puml
│   ├── student-class-diagram.png
│   └── student-test-cases.md
└── src/
    ├── main/java/edu/university/studentmanagement/
    │   ├── Course.java
    │   ├── Enrollment.java
    │   ├── EnrollmentStatus.java
    │   ├── Main.java
    │   ├── Student.java
    │   └── StudentManagementService.java
    └── test/java/edu/university/studentmanagement/
        ├── CourseTest.java
        ├── EnrollmentTest.java
        ├── StudentManagementServiceTest.java
        └── StudentTest.java
```

## Installation

1. Install **JDK 17 or newer** and make sure `java` is on the path.
2. Install **Apache Maven 3.9 or newer** and make sure `mvn` is on the path.
3. Clone this repository and open the project directory.

Check the tools:

```bash
java -version
mvn -version
```

The first Maven command downloads JUnit and the build plugins. That step needs a network connection.

## How to run the application

From the project directory:

```bash
mvn -q exec:java
```

The same program can be packaged and started with `java`:

```bash
mvn -q package
java -jar target/student-management-system-1.0.0.jar
```

The demonstration registers three students, adds three courses, enrolls the students, and drops one enrollment. Ayse Yilmaz and Mehmet Kaya are sample records used only to show the class model.

## How to execute the unit tests

```bash
mvn test
```

The tests cover successful registration, course creation, and enrollment, duplicate students, duplicate courses, duplicate enrollments, course capacity, invalid student data, and invalid course data. They also cover dropping an enrollment and the validation inside `Student`, `Course`, and `Enrollment`.

The written test cases for the `Student` class are in [`docs/student-test-cases.md`](docs/student-test-cases.md). That document records the objective, input, expected result, actual result, and pass or fail status of each student test. `StudentTest` checks valid creation, student ID, names, email, major, null and empty values, trimming, lower-case email, `getFullName()`, `equals()`, and `hashCode()`.

## Example console output

```text
Student Management System
Ekin Devrim Adsay - 20232468

Registered students
-------------------
20232468   Ekin Devrim Adsay    Software Engineering     ekin.devrim.adsay@university.edu
20231001   Ayse Yilmaz          Computer Engineering     ayse.yilmaz@university.edu
20231002   Mehmet Kaya          Information Systems      mehmet.kaya@university.edu

Courses
-------
SE201  Object-Oriented Design       4 credits, capacity 30
SE210  Software Requirements        3 credits, capacity 25
CS101  Programming Fundamentals     4 credits, capacity 40

Enrollments
-----------
E001  20232468   Ekin Devrim Adsay    SE201  Object-Oriented Design       2026-11-23  ACTIVE
E002  20232468   Ekin Devrim Adsay    SE210  Software Requirements        2026-11-23  ACTIVE
E003  20231001   Ayse Yilmaz          SE201  Object-Oriented Design       2026-11-23  ACTIVE
E004  20231002   Mehmet Kaya          CS101  Programming Fundamentals     2026-11-23  ACTIVE
E005  20231001   Ayse Yilmaz          CS101  Programming Fundamentals     2026-11-23  DROPPED
```

# Student Management System

Student Class Implementation project for the Software Engineering course.

**Student name:** Ekin Devrim Adsay  
**Student ID:** 20232468  
**GitHub username:** ekindevrim0  
**Repository:** https://github.com/ekindevrim0/student-class-diagram-20232468-ekin-devrim-adsay

## Project description

This repository contains my Student Class Implementation work for six assignments:

1. **Class diagram to code.** "Consider a student class diagram. Map the design to code using appropriate resources." The classes `Student`, `Course`, `Enrollment`, `EnrollmentStatus`, and `StudentManagementService` implement the PlantUML diagram in `docs/student-class-diagram.puml`.
2. **Test cases for the student class.** "Define a test case for the student implementation class." `StudentTest` implements the test cases, and `docs/student-test-cases.md` documents them.
3. **Simple API using HTTP methods.** "Developing a Simple API Using HTTP Methods for Student Class Implementation." A Spring Boot REST API manages students at `/api/students` with `GET`, `POST`, `PUT`, and `DELETE`.
4. **Student management GUI.** "Build a simple GUI for the Student class Diagram." A Java Swing window manages students by calling that REST API.
5. **Modernized GUI design.** The same Swing window was restyled as a university admin dashboard. It still talks only to the REST API.
6. **Functional sidebar navigation.** Dashboard, Students, and Student Management open separate views in the same window.

The project is a small student management system: students are registered, courses are added, and enrollments connect the two. The REST API creates students through the same `Student` class, so it applies the same validation rules as the rest of the project.

## Project objectives

- Translate the class diagram into Java classes, fields, methods, and an enumeration.
- Model the many-to-many relationship between students and courses with an enrollment association.
- Keep registration, duplicate, and capacity rules in one service class.
- Define and run test cases for the `Student` class.
- Provide students through a REST API that uses standard HTTP methods, JSON, and status codes.
- Show the result with a console program, a running API, a desktop GUI, and automated tests.

## Programming language

The implementation uses **Java 17**. Java is a natural fit for this assignment because the diagram is made of classes, attributes, operations, and relationships. Each UML class becomes a `.java` file, `EnrollmentStatus` becomes an `enum`, and the associations become fields.

`pom.xml` sets the Java version to 17, so the source stays on the Java 17 language level. A JDK 17 or any newer JDK can compile and run it.

## Technologies and resources

- **Java 17** for the application and the class model.
- **Apache Maven** for the standard project layout, compilation, and test run.
- **Spring Boot 3.5** (Spring Web MVC, embedded Tomcat, and Jackson for JSON) for the REST API.
- **JUnit 5 (Jupiter)** for the unit tests.
- **Spring Boot Test with MockMvc** for the API tests.
- **Postman** for sending requests to the running API by hand.
- **Java Swing** for the desktop student management window.
- **FlatLaf 3.8** for the modern Swing look and feel.
- **Java HttpClient** and **Jackson** for the GUI's calls to the REST API.
- **PlantUML** for the class diagram source.
- UML class-diagram notation, including association classes, multiplicities, and enumerations.

The domain classes and the console demonstration use only the Java standard library. Spring Boot is used by the REST API. JUnit and the Spring Boot test tools are test dependencies.

## UML class diagram

The diagram source is [`docs/student-class-diagram.puml`](docs/student-class-diagram.puml). A rendered copy is included below. The source can also be opened in a PlantUML plugin or pasted into the [PlantUML web server](https://www.plantuml.com/plantuml/uml/).

![Student class diagram](docs/student-class-diagram.png)

The diagram contains:

- `Student`, `Course`, `Enrollment`, and `EnrollmentStatus`
- `StudentManagementService`, which applies the business rules
- `Main`, the console demonstration
- The attributes and public operations of each type
- The relationships and multiplicities described below

The diagram covers the domain model from the first assignment. The REST API classes from the third assignment are described in the [REST API](#rest-api) section.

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

## REST API

The API is a Spring Boot application that manages students with JSON over HTTP. It runs on `http://localhost:8080` by default, and every endpoint starts with `/api/students`.

### Layers

| Layer | Class | Responsibility |
| --- | --- | --- |
| Controller | `StudentController` | Maps HTTP requests to service calls and returns the response status. |
| Error handling | `ApiExceptionHandler` | Turns errors into JSON problem details with the matching status code. |
| Service | `StudentService` | Applies the API rules: unique IDs, valid IDs in the URL, and the update and delete checks. |
| Data access | `StudentRepository` | Stores students in memory. |
| Data transfer | `StudentRequest`, `StudentResponse` | Describe the JSON request and response bodies. |
| Domain | `Student` | Validates every field. The class is unchanged from the earlier assignments. |

The API classes are in the package `edu.university.studentmanagement.api`, and `StudentApiApplication` starts the application. Students are kept in memory, so the list is empty every time the application starts.

### Endpoints

| Method | Endpoint | Purpose | Success | Errors |
| --- | --- | --- | --- | --- |
| `GET` | `/api/students` | List all students | `200 OK` | none |
| `GET` | `/api/students/{id}` | Get one student | `200 OK` | `400` invalid ID, `404` not found |
| `POST` | `/api/students` | Create a student | `201 Created` | `400` invalid data, `409` ID already used |
| `PUT` | `/api/students/{id}` | Update a student | `200 OK` | `400` invalid data or ID, `404` not found |
| `DELETE` | `/api/students/{id}` | Delete a student | `204 No Content` | `400` invalid ID, `404` not found |

### HTTP methods

- **GET** reads data and never changes it. `GET /api/students` returns a JSON array of all students, and `GET /api/students/{id}` returns one student.
- **POST** creates a new student from the JSON body. The response is `201 Created` with the new student in the body and its URL in the `Location` header.
- **PUT** replaces the first name, last name, email, and major of an existing student. The student ID comes from the URL and cannot be changed. The body may leave out `studentId`; if it is included, it must match the URL.
- **DELETE** removes a student. The response is `204 No Content` with an empty body.

### Status codes

| Code | When it is returned |
| --- | --- |
| `200 OK` | A student or the student list was returned, or an update succeeded. |
| `201 Created` | A new student was stored. |
| `204 No Content` | A student was deleted. |
| `400 Bad Request` | The body is not valid JSON, a field is invalid, the ID in the URL has the wrong format, or the ID in the body does not match the URL. |
| `404 Not Found` | No student has the requested ID. |
| `409 Conflict` | `POST` used a student ID that already exists. |

An ID in the URL must have 4 to 20 letters, digits, or hyphens. A well-formed ID that is not stored, such as `20239999`, returns `404`. A malformed ID, such as `ab`, returns `400`.

### Example request bodies

Create a student with `POST /api/students`:

```json
{
  "studentId": "20232468",
  "firstName": "Ekin Devrim",
  "lastName": "Adsay",
  "email": "ekin.devrim.adsay@university.edu",
  "major": "Software Engineering"
}
```

Update that student with `PUT /api/students/20232468`:

```json
{
  "studentId": "20232468",
  "firstName": "Ekin Devrim",
  "lastName": "Adsay",
  "email": "ekin.adsay@university.edu",
  "major": "Computer Engineering"
}
```

Every field follows the [business rules](#business-rules) above. Text values are trimmed, and the email is stored in lower case.

### Example responses

These responses were recorded from the running application.

`POST /api/students` returns `201 Created`. The `Location` header uses the host from the request, for example `http://localhost:8080/api/students/20232468`. The body is the stored student, including the full name built by `getFullName()`:

```json
{
  "studentId": "20232468",
  "firstName": "Ekin Devrim",
  "lastName": "Adsay",
  "fullName": "Ekin Devrim Adsay",
  "email": "ekin.devrim.adsay@university.edu",
  "major": "Software Engineering"
}
```

`GET /api/students` returns `200 OK` after a second student, Ayse Yilmaz, has been created:

```json
[
  {
    "studentId": "20232468",
    "firstName": "Ekin Devrim",
    "lastName": "Adsay",
    "fullName": "Ekin Devrim Adsay",
    "email": "ekin.devrim.adsay@university.edu",
    "major": "Software Engineering"
  },
  {
    "studentId": "20231001",
    "firstName": "Ayse",
    "lastName": "Yilmaz",
    "fullName": "Ayse Yilmaz",
    "email": "ayse.yilmaz@university.edu",
    "major": "Computer Engineering"
  }
]
```

`PUT /api/students/20232468` with the update body above returns `200 OK`:

```json
{
  "studentId": "20232468",
  "firstName": "Ekin Devrim",
  "lastName": "Adsay",
  "fullName": "Ekin Devrim Adsay",
  "email": "ekin.adsay@university.edu",
  "major": "Computer Engineering"
}
```

`DELETE /api/students/20231001` returns `204 No Content` with an empty body.

Errors use the problem details format from RFC 9457, with the content type `application/problem+json`. After the delete above, `GET /api/students/20231001` returns `404 Not Found`:

```json
{
  "type": "about:blank",
  "title": "Not Found",
  "status": 404,
  "detail": "Student not found: 20231001",
  "instance": "/api/students/20231001"
}
```

The other errors have the same shape:

| Request | Status | `detail` |
| --- | --- | --- |
| `POST /api/students` with the email `not-an-email` | `400` | `Email address is not valid.` |
| `GET /api/students/ab` | `400` | `Student ID must be 4 to 20 letters, digits, or hyphens.` |
| `POST /api/students` with malformed JSON | `400` | `Failed to read request` |
| `PUT /api/students/20232468` with a different `studentId` in the body | `400` | `Student ID in the request body must match the ID in the URL.` |
| `POST /api/students` with an ID that already exists | `409` | `Student already exists: 20232468` |

## Project folder structure

```text
student-class-diagram-20232468-ekin-devrim-adsay/
├── pom.xml
├── README.md
├── .gitignore
├── docs/
│   ├── student-class-diagram.puml
│   ├── student-class-diagram.png
│   ├── student-test-cases.md
│   ├── student-api.postman_collection.json
│   └── gui-screenshot.png
└── src/
    ├── main/java/edu/university/studentmanagement/
    │   ├── Course.java
    │   ├── Enrollment.java
    │   ├── EnrollmentStatus.java
    │   ├── Main.java
    │   ├── Student.java
    │   ├── StudentManagementService.java
    │   ├── api/
    │   │   ├── StudentApiApplication.java
    │   │   ├── controller/
    │   │   │   ├── ApiExceptionHandler.java
    │   │   │   └── StudentController.java
    │   │   ├── dto/
    │   │   │   ├── StudentRequest.java
    │   │   │   └── StudentResponse.java
    │   │   ├── repository/
    │   │   │   └── StudentRepository.java
    │   │   └── service/
    │   │       ├── DuplicateStudentException.java
    │   │       ├── StudentNotFoundException.java
    │   │       └── StudentService.java
    │   └── gui/
    │       ├── GuiNavigation.java
    │       ├── StudentApiClient.java
    │       ├── StudentApiException.java
    │       ├── StudentFormValidator.java
    │       ├── StudentManagementGui.java
    │       ├── StudentSearch.java
    │       └── StudentTableModel.java
    └── test/java/edu/university/studentmanagement/
        ├── CourseTest.java
        ├── EnrollmentTest.java
        ├── StudentManagementServiceTest.java
        ├── StudentTest.java
        ├── api/
        │   ├── controller/
        │   │   └── StudentControllerTest.java
        │   └── service/
        │       └── StudentServiceTest.java
        └── gui/
            ├── GuiNavigationTest.java
            ├── StudentApiClientTest.java
            └── StudentGuiLogicTest.java
```

## Installation

1. Install **JDK 17 or newer** and make sure `java` is on the path.
2. Install **Apache Maven 3.9 or newer** and make sure `mvn` is on the path.
3. Clone this repository and open the project directory:

```bash
git clone https://github.com/ekindevrim0/student-class-diagram-20232468-ekin-devrim-adsay.git
cd student-class-diagram-20232468-ekin-devrim-adsay
```

Check the tools:

```bash
java -version
mvn -version
```

The first Maven command downloads Spring Boot, JUnit, and the build plugins. That step needs a network connection.

## How to run the application

### REST API

Start the API with Maven:

```bash
mvn spring-boot:run
```

Or build the executable jar and start it with `java`. `mvn package` runs the tests before it builds the jar:

```bash
mvn package
java -jar target/student-management-system-1.0.0.jar
```

The API is ready when the log shows `Started StudentApiApplication`. It listens on `http://localhost:8080`. Opening `http://localhost:8080/api/students` in a browser shows `[]` until a student is created. Press `Ctrl+C` to stop the application.

### Console demonstration

The console program from the first assignment still runs on its own:

```bash
mvn -q exec:java
```

The demonstration registers three students, adds three courses, enrolls the students, and drops one enrollment. Ayse Yilmaz and Mehmet Kaya are sample records used only to show the class model.

## Testing the API with Postman

1. Start the API as shown above.
2. In Postman, choose **Import** and select [`docs/student-api.postman_collection.json`](docs/student-api.postman_collection.json).
3. Open the collection **Student API - Ekin Devrim Adsay (20232468)** and send the requests in order, or choose **Run collection** to send all of them.

The collection uses the variable `baseUrl`, set to `http://localhost:8080`. Each request includes a Postman test that checks the expected status code:

| # | Request | Expected status |
| --- | --- | --- |
| 1 | `POST /api/students` for Ekin Devrim Adsay | `201` |
| 2 | `POST /api/students` for Ayse Yilmaz | `201` |
| 3 | `GET /api/students` | `200` |
| 4 | `GET /api/students/20232468` | `200` |
| 5 | `PUT /api/students/20232468` | `200` |
| 6 | `DELETE /api/students/20231001` | `204` |
| 7 | `GET /api/students/20231001` | `404` |
| 8 | `PUT /api/students/20231001` | `404` |
| 9 | `DELETE /api/students/20231001` | `404` |
| 10 | `POST /api/students` with an existing ID | `409` |
| 11 | `POST /api/students` with an invalid email | `400` |
| 12 | `GET /api/students/ab` | `400` |

Students are kept in memory, so restart the application before running the collection again.

To create a request by hand, choose the method and enter the URL, for example `http://localhost:8080/api/students`. For `POST` and `PUT`, open **Body**, choose **raw** and **JSON**, and paste one of the example request bodies above.

## How to execute the unit tests

```bash
mvn clean test
```

The suite has 75 tests in nine test classes:

| Test class | Tests | What it covers |
| --- | --- | --- |
| `StudentTest` | 18 | Validation, trimming, lower-case email, `getFullName()`, `equals()`, and `hashCode()` of `Student` |
| `CourseTest` | 2 | Course creation and validation |
| `EnrollmentTest` | 3 | Enrollment creation, dropping, and completion |
| `StudentManagementServiceTest` | 13 | Registration, duplicates, enrollment, capacity, and dropping in the console model |
| `StudentControllerTest` | 19 | Every API endpoint, including invalid IDs, unknown students, invalid data, and malformed JSON |
| `StudentServiceTest` | 8 | The API service rules, tested without Spring |
| `StudentApiClientTest` | 7 | GUI client requests, JSON handling, and 400, 404, 409, and connection errors |
| `StudentGuiLogicTest` | 3 | Table model, search filtering, and required-field checks |
| `GuiNavigationTest` | 2 | Sidebar view names, section titles, and rejection of unknown views |

`StudentControllerTest` starts the Spring application with `@SpringBootTest` and sends requests through `MockMvc`. It tests the controller, service, repository, and error handling together without opening a network port.

The written test cases for the `Student` class are in [`docs/student-test-cases.md`](docs/student-test-cases.md). That document records the objective, input, expected result, actual result, and pass or fail status of each student test. `StudentTest` checks valid creation, student ID, names, email, major, null and empty values, trimming, lower-case email, `getFullName()`, `equals()`, and `hashCode()`. The 36-test total in that document belongs to the earlier November 2026 run. The current complete suite is 75 tests.

## FINAL PROJECT - STUDENT MANAGEMENT GUI

The final project adds a desktop window for the student class implementation. The window does not keep its own student list. Every add, update, delete, search, and refresh operation calls the existing REST API at `/api/students`.

### GUI technologies

- Java Swing for the window, form, table, and dialogs.
- FlatLaf 3.8 for the light dashboard look and feel.
- Java `HttpClient` for `GET`, `POST`, `PUT`, and `DELETE`.
- Jackson, already provided by Spring Boot, for the JSON request and response bodies.
- `SwingWorker` so HTTP calls run in the background and the window stays responsive.

### GUI features

- Window title: Student Management System.
- A dark sidebar with Dashboard, Students, and Student Management, plus the student name and ID. Each button opens a different view in the same window.
- A header with the title, subtitle, current section, and a live API connection indicator.
- **Dashboard** shows the live student count, API connection status, and shortcuts to the other views.
- **Students** shows the student table, search field, Refresh, and Open Student.
- **Student Management** shows the student form and the add, update, delete, and clear actions.
- Form fields for the existing student attributes: student ID, first name, last name, email, and major.
- A table of students with those fields. Selecting a row keeps that student available when the view changes. Double-clicking a row opens Student Management.
- **Add Student** checks that every field is filled, sends `POST /api/students`, shows the result, and reloads the table.
- **Update Student** uses the selected student and sends `PUT /api/students/{id}`.
- **Delete Student** asks for confirmation, then sends `DELETE /api/students/{id}`.
- **Refresh** sends `GET /api/students` and reloads the table.
- **Search** loads the current list and shows students whose ID or name matches the search text. Searching does not change any student.
- **Clear Form** empties the fields and clears the table selection.
- An empty-state message when no students are available or no search matches are found.

Empty fields are rejected in the window. Invalid IDs, invalid email addresses, duplicate IDs, and missing students are rejected by the API. The window shows the API message for HTTP 400, 404, and 409. If the API is not running, the window shows a connection error and tells the user to start the API with `mvn spring-boot:run`.

### How the GUI uses the REST API

| GUI action | HTTP request |
| --- | --- |
| Refresh, and the list used by Search | `GET /api/students` |
| Add Student | `POST /api/students` |
| Update Student | `PUT /api/students/{id}` |
| Delete Student | `DELETE /api/students/{id}` |

The JSON fields are the same as the API: `studentId`, `firstName`, `lastName`, `email`, and `major`. The default API address is `http://localhost:8080`.

### How to start the API and the GUI

Open two terminals in the project directory.

1. Start the REST API and leave it running:

```bash
mvn spring-boot:run
```

2. In the second terminal, start the GUI:

```bash
mvn -Pgui exec:java
```

`mvn -q exec:java` still starts the console demonstration. `java -jar target/student-management-system-1.0.0.jar` still starts the REST API.

To build and test the whole project:

```bash
mvn clean test
mvn package
```

The GUI needs a desktop display. The automated tests do not open the window. They test the API client, the table model, searching, required-field checks, and the sidebar view names.

### Screenshot

The image below is the running GUI on the Dashboard view after it loaded students from the REST API.

![Student Management System GUI](docs/gui-screenshot.png)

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

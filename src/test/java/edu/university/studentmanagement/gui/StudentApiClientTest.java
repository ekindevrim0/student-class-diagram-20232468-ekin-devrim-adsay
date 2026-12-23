package edu.university.studentmanagement.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import edu.university.studentmanagement.api.dto.StudentRequest;
import edu.university.studentmanagement.api.dto.StudentResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StudentApiClientTest {

    private HttpServer server;
    private StudentApiClient client;
    private final AtomicReference<String> lastMethod = new AtomicReference<>();
    private final AtomicReference<String> lastPath = new AtomicReference<>();
    private final AtomicReference<String> lastBody = new AtomicReference<>();

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/api/students", this::handleStudents);
        server.start();
        client = new StudentApiClient("http://127.0.0.1:" + server.getAddress().getPort());
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    @Test
    void listsStudentsFromTheApi() {
        List<StudentResponse> students = client.listStudents();

        assertEquals("GET", lastMethod.get());
        assertEquals("/api/students", lastPath.get());
        assertEquals(1, students.size());
        assertEquals("20232468", students.get(0).studentId());
        assertEquals("Ekin Devrim Adsay", students.get(0).fullName());
    }

    @Test
    void getsOneStudentById() {
        StudentResponse student = client.getStudent("20232468");

        assertEquals("GET", lastMethod.get());
        assertEquals("/api/students/20232468", lastPath.get());
        assertEquals("Software Engineering", student.major());
    }

    @Test
    void createsAStudentWithPost() {
        StudentResponse created = client.createStudent(request());

        assertEquals("POST", lastMethod.get());
        assertEquals("/api/students", lastPath.get());
        assertTrue(lastBody.get().contains("\"studentId\":\"20232468\""));
        assertEquals("20232468", created.studentId());
    }

    @Test
    void updatesAStudentWithPut() {
        StudentResponse updated = client.updateStudent("20232468", request());

        assertEquals("PUT", lastMethod.get());
        assertEquals("/api/students/20232468", lastPath.get());
        assertEquals("20232468", updated.studentId());
    }

    @Test
    void deletesAStudentWithDelete() {
        client.deleteStudent("20232468");

        assertEquals("DELETE", lastMethod.get());
        assertEquals("/api/students/20232468", lastPath.get());
    }

    @Test
    void reportsBadRequestNotFoundAndConflict() {
        StudentApiException badRequest = assertThrows(StudentApiException.class, () -> client.getStudent("bad"));
        assertEquals(400, badRequest.getStatusCode());
        assertEquals("Student ID must be 4 to 20 letters, digits, or hyphens.", badRequest.getMessage());

        StudentApiException missing = assertThrows(StudentApiException.class, () -> client.getStudent("20239999"));
        assertEquals(404, missing.getStatusCode());
        assertEquals("Student not found: 20239999", missing.getMessage());

        StudentApiException duplicate = assertThrows(StudentApiException.class, () -> client.createStudent(duplicateRequest()));
        assertEquals(409, duplicate.getStatusCode());
        assertEquals("Student already exists: 20232468", duplicate.getMessage());
    }

    @Test
    void reportsWhenTheApiIsNotRunning() {
        StudentApiClient offline = new StudentApiClient("http://127.0.0.1:1");

        StudentApiException error = assertThrows(StudentApiException.class, offline::listStudents);

        assertTrue(error.isConnectionError());
        assertTrue(error.getMessage().contains("Cannot connect to the student API"));
        assertTrue(error.getMessage().contains("mvn spring-boot:run"));
    }

    private void handleStudents(HttpExchange exchange) throws IOException {
        lastMethod.set(exchange.getRequestMethod());
        lastPath.set(exchange.getRequestURI().getPath());
        lastBody.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));

        String path = lastPath.get();
        String method = lastMethod.get();
        if ("GET".equals(method) && "/api/students".equals(path)) {
            write(exchange, 200, "[" + studentJson() + "]");
        } else if ("GET".equals(method) && path.endsWith("/bad")) {
            writeProblem(exchange, 400, "Student ID must be 4 to 20 letters, digits, or hyphens.");
        } else if ("GET".equals(method) && path.endsWith("/20239999")) {
            writeProblem(exchange, 404, "Student not found: 20239999");
        } else if ("GET".equals(method)) {
            write(exchange, 200, studentJson());
        } else if ("POST".equals(method) && lastBody.get().contains("\"studentId\":\"20230000\"")) {
            writeProblem(exchange, 409, "Student already exists: 20232468");
        } else if ("POST".equals(method)) {
            write(exchange, 201, studentJson());
        } else if ("PUT".equals(method)) {
            write(exchange, 200, studentJson());
        } else if ("DELETE".equals(method)) {
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
        } else {
            writeProblem(exchange, 405, "Method not allowed");
        }
    }

    private static void writeProblem(HttpExchange exchange, int status, String detail) throws IOException {
        String body = "{\"status\":" + status + ",\"detail\":\"" + detail + "\"}";
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/problem+json");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }

    private static void write(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }

    private static String studentJson() {
        return """
                {"studentId":"20232468","firstName":"Ekin Devrim","lastName":"Adsay","fullName":"Ekin Devrim Adsay","email":"ekin.devrim.adsay@university.edu","major":"Software Engineering"}
                """;
    }

    private static StudentRequest request() {
        return new StudentRequest(
                "20232468", "Ekin Devrim", "Adsay", "ekin.devrim.adsay@university.edu", "Software Engineering");
    }

    private static StudentRequest duplicateRequest() {
        return new StudentRequest(
                "20230000", "Ekin Devrim", "Adsay", "ekin.devrim.adsay@university.edu", "Software Engineering");
    }
}

package edu.university.studentmanagement.gui;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.university.studentmanagement.api.dto.StudentRequest;
import edu.university.studentmanagement.api.dto.StudentResponse;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

/**
 * Calls the existing student REST API with Java's HTTP client and Jackson.
 * The GUI uses this class for every student operation.
 */
public class StudentApiClient {

    public static final String DEFAULT_BASE_URL = "http://localhost:8080";

    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(3);
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(8);

    private final String baseUrl;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public StudentApiClient() {
        this(DEFAULT_BASE_URL);
    }

    public StudentApiClient(String baseUrl) {
        this.baseUrl = trimTrailingSlash(baseUrl);
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(CONNECT_TIMEOUT)
                .build();
        this.objectMapper = new ObjectMapper();
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public List<StudentResponse> listStudents() {
        HttpResponse<String> response = send(request("/api/students").GET().build());
        requireStatus(response, 200);
        try {
            return objectMapper.readValue(response.body(), new TypeReference<List<StudentResponse>>() {
            });
        } catch (JsonProcessingException exception) {
            throw new StudentApiException("The API returned a student list that could not be read.", exception);
        }
    }

    public StudentResponse getStudent(String studentId) {
        HttpResponse<String> response = send(request(studentPath(studentId)).GET().build());
        requireStatus(response, 200);
        return readStudent(response.body());
    }

    public StudentResponse createStudent(StudentRequest request) {
        HttpResponse<String> response = send(jsonRequest("/api/students", request).POST(jsonBody(request)).build());
        requireStatus(response, 201);
        return readStudent(response.body());
    }

    public StudentResponse updateStudent(String studentId, StudentRequest request) {
        HttpResponse<String> response = send(jsonRequest(studentPath(studentId), request).PUT(jsonBody(request)).build());
        requireStatus(response, 200);
        return readStudent(response.body());
    }

    public void deleteStudent(String studentId) {
        HttpResponse<String> response = send(request(studentPath(studentId)).DELETE().build());
        requireStatus(response, 204);
    }

    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create(baseUrl + path))
                .timeout(REQUEST_TIMEOUT)
                .header("Accept", "application/json");
    }

    private HttpRequest.Builder jsonRequest(String path, StudentRequest request) {
        return request(path).header("Content-Type", "application/json");
    }

    private HttpRequest.BodyPublisher jsonBody(StudentRequest request) {
        try {
            return HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(request), StandardCharsets.UTF_8);
        } catch (JsonProcessingException exception) {
            throw new StudentApiException("The student data could not be converted to JSON.", exception);
        }
    }

    private HttpResponse<String> send(HttpRequest request) {
        try {
            return httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (IOException exception) {
            throw new StudentApiException(
                    "Cannot connect to the student API at " + baseUrl
                            + ".\nStart the API first with: mvn spring-boot:run",
                    exception);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new StudentApiException("The request to the student API was interrupted.", exception);
        }
    }

    private void requireStatus(HttpResponse<String> response, int expectedStatus) {
        if (response.statusCode() == expectedStatus) {
            return;
        }
        throw new StudentApiException(response.statusCode(), describeError(response));
    }

    private String describeError(HttpResponse<String> response) {
        String detail = readDetail(response.body());
        return switch (response.statusCode()) {
            case 400 -> detail == null ? "The student information is not valid." : detail;
            case 404 -> detail == null ? "The student was not found." : detail;
            case 409 -> detail == null ? "A student with this ID already exists." : detail;
            default -> detail == null
                    ? "The API returned HTTP " + response.statusCode() + "."
                    : detail;
        };
    }

    private String readDetail(String body) {
        if (body == null || body.isBlank()) {
            return null;
        }
        try {
            JsonNode node = objectMapper.readTree(body);
            JsonNode detail = node.get("detail");
            if (detail != null && !detail.asText().isBlank()) {
                return detail.asText();
            }
        } catch (JsonProcessingException ignored) {
            return null;
        }
        return null;
    }

    private StudentResponse readStudent(String body) {
        try {
            return objectMapper.readValue(body, StudentResponse.class);
        } catch (JsonProcessingException exception) {
            throw new StudentApiException("The API returned a student that could not be read.", exception);
        }
    }

    private static String studentPath(String studentId) {
        String encoded = URLEncoder.encode(studentId, StandardCharsets.UTF_8).replace("+", "%20");
        return "/api/students/" + encoded;
    }

    private static String trimTrailingSlash(String baseUrl) {
        if (baseUrl.endsWith("/")) {
            return baseUrl.substring(0, baseUrl.length() - 1);
        }
        return baseUrl;
    }
}

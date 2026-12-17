package edu.university.studentmanagement.api.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import edu.university.studentmanagement.api.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@SpringBootTest
@AutoConfigureMockMvc
class StudentControllerTest {

    private static final String INVALID_ID_MESSAGE = "Student ID must be 4 to 20 letters, digits, or hyphens.";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentRepository studentRepository;

    @BeforeEach
    void clearStudents() {
        studentRepository.deleteAll();
    }

    @Test
    void getAllStudentsReturnsEmptyListWhenNoStudentsExist() throws Exception {
        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void getAllStudentsReturnsEveryStudentInCreationOrder() throws Exception {
        createStudent(ekinJson());
        createStudent(ayseJson());

        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].studentId").value("20232468"))
                .andExpect(jsonPath("$[1].studentId").value("20231001"));
    }

    @Test
    void getStudentByIdReturnsTheStudent() throws Exception {
        createStudent(ekinJson());

        mockMvc.perform(get("/api/students/20232468"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.studentId").value("20232468"))
                .andExpect(jsonPath("$.firstName").value("Ekin Devrim"))
                .andExpect(jsonPath("$.lastName").value("Adsay"))
                .andExpect(jsonPath("$.fullName").value("Ekin Devrim Adsay"))
                .andExpect(jsonPath("$.email").value("ekin.devrim.adsay@university.edu"))
                .andExpect(jsonPath("$.major").value("Software Engineering"));
    }

    @Test
    void getStudentByIdReturnsNotFoundForUnknownStudent() throws Exception {
        mockMvc.perform(get("/api/students/20239999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Student not found: 20239999"));
    }

    @Test
    void getStudentByIdReturnsBadRequestForInvalidId() throws Exception {
        mockMvc.perform(get("/api/students/ab"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(INVALID_ID_MESSAGE));
        mockMvc.perform(get("/api/students/2023_2468"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(INVALID_ID_MESSAGE));
    }

    @Test
    void createStudentReturnsCreatedWithLocationHeader() throws Exception {
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ekinJson()))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/students/20232468"))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.studentId").value("20232468"))
                .andExpect(jsonPath("$.fullName").value("Ekin Devrim Adsay"));

        mockMvc.perform(get("/api/students/20232468"))
                .andExpect(status().isOk());
    }

    @Test
    void createStudentTrimsValuesAndStoresEmailInLowerCase() throws Exception {
        String json = studentJson(
                " 20232468 ", " Ekin Devrim ", " Adsay ", " Ekin.Devrim.Adsay@University.EDU ", " Software Engineering ");

        mockMvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/students/20232468"))
                .andExpect(jsonPath("$.studentId").value("20232468"))
                .andExpect(jsonPath("$.firstName").value("Ekin Devrim"))
                .andExpect(jsonPath("$.email").value("ekin.devrim.adsay@university.edu"))
                .andExpect(jsonPath("$.major").value("Software Engineering"));
    }

    @Test
    void createStudentReturnsConflictWhenIdIsAlreadyUsed() throws Exception {
        createStudent(ekinJson());

        mockMvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON).content(ekinJson()))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Student already exists: 20232468"));
    }

    @Test
    void createStudentReturnsBadRequestForInvalidData() throws Exception {
        expectBadRequest(post("/api/students"),
                studentJson("20232468", "Ekin Devrim", "Adsay", "not-an-email", "Software Engineering"),
                "Email address is not valid.");
        expectBadRequest(post("/api/students"),
                studentJson("20232468", " ", "Adsay", "ekin.devrim.adsay@university.edu", "Software Engineering"),
                "First name is required.");
        expectBadRequest(post("/api/students"),
                studentJson("12", "Ekin Devrim", "Adsay", "ekin.devrim.adsay@university.edu", "Software Engineering"),
                INVALID_ID_MESSAGE);
        expectBadRequest(post("/api/students"),
                """
                {
                  "firstName": "Ekin Devrim",
                  "lastName": "Adsay",
                  "email": "ekin.devrim.adsay@university.edu",
                  "major": "Software Engineering"
                }
                """,
                "Student ID is required.");

        mockMvc.perform(get("/api/students"))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void createStudentReturnsBadRequestForMalformedJson() throws Exception {
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\": \"20232468\","))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Bad Request"));
    }

    @Test
    void updateStudentReturnsTheUpdatedStudent() throws Exception {
        createStudent(ekinJson());
        String updatedJson = studentJson(
                "20232468", "Ekin Devrim", "Adsay", "ekin.adsay@university.edu", "Computer Engineering");

        mockMvc.perform(put("/api/students/20232468").contentType(MediaType.APPLICATION_JSON).content(updatedJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value("20232468"))
                .andExpect(jsonPath("$.email").value("ekin.adsay@university.edu"))
                .andExpect(jsonPath("$.major").value("Computer Engineering"));

        mockMvc.perform(get("/api/students/20232468"))
                .andExpect(jsonPath("$.email").value("ekin.adsay@university.edu"))
                .andExpect(jsonPath("$.major").value("Computer Engineering"));
    }

    @Test
    void updateStudentAcceptsBodyWithoutStudentId() throws Exception {
        createStudent(ekinJson());
        String bodyWithoutId = """
                {
                  "firstName": "Ekin Devrim",
                  "lastName": "Adsay",
                  "email": "ekin.devrim.adsay@university.edu",
                  "major": "Data Science"
                }
                """;

        mockMvc.perform(put("/api/students/20232468").contentType(MediaType.APPLICATION_JSON).content(bodyWithoutId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value("20232468"))
                .andExpect(jsonPath("$.major").value("Data Science"));
    }

    @Test
    void updateStudentReturnsNotFoundForUnknownStudent() throws Exception {
        mockMvc.perform(put("/api/students/20239999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentJson(
                                "20239999", "Ayse", "Yilmaz", "ayse.yilmaz@university.edu", "Computer Engineering")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Student not found: 20239999"));
    }

    @Test
    void updateStudentReturnsBadRequestForInvalidDataAndKeepsTheStoredStudent() throws Exception {
        createStudent(ekinJson());

        expectBadRequest(put("/api/students/20232468"),
                studentJson("20232468", "Ekin Devrim", "Adsay", "not-an-email", "Software Engineering"),
                "Email address is not valid.");

        mockMvc.perform(get("/api/students/20232468"))
                .andExpect(jsonPath("$.email").value("ekin.devrim.adsay@university.edu"));
    }

    @Test
    void updateStudentReturnsBadRequestWhenBodyIdDoesNotMatchUrl() throws Exception {
        createStudent(ekinJson());

        expectBadRequest(put("/api/students/20232468"), ayseJson(),
                "Student ID in the request body must match the ID in the URL.");
    }

    @Test
    void updateStudentReturnsBadRequestForInvalidId() throws Exception {
        expectBadRequest(put("/api/students/ab"), ekinJson(), INVALID_ID_MESSAGE);
    }

    @Test
    void deleteStudentReturnsNoContentAndRemovesTheStudent() throws Exception {
        createStudent(ekinJson());

        mockMvc.perform(delete("/api/students/20232468"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        mockMvc.perform(get("/api/students/20232468"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteStudentReturnsNotFoundForUnknownStudent() throws Exception {
        mockMvc.perform(delete("/api/students/20239999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Student not found: 20239999"));
    }

    @Test
    void deleteStudentReturnsBadRequestForInvalidId() throws Exception {
        mockMvc.perform(delete("/api/students/ab"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(INVALID_ID_MESSAGE));
    }

    private void createStudent(String json) throws Exception {
        mockMvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated());
    }

    private void expectBadRequest(MockHttpServletRequestBuilder request, String json, String detail) throws Exception {
        mockMvc.perform(request.contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(detail));
    }

    private static String ekinJson() {
        return studentJson(
                "20232468", "Ekin Devrim", "Adsay", "ekin.devrim.adsay@university.edu", "Software Engineering");
    }

    private static String ayseJson() {
        return studentJson("20231001", "Ayse", "Yilmaz", "ayse.yilmaz@university.edu", "Computer Engineering");
    }

    private static String studentJson(String studentId, String firstName, String lastName, String email, String major) {
        return """
                {
                  "studentId": "%s",
                  "firstName": "%s",
                  "lastName": "%s",
                  "email": "%s",
                  "major": "%s"
                }
                """.formatted(studentId, firstName, lastName, email, major);
    }
}

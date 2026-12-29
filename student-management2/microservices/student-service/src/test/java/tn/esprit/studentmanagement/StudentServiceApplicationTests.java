package tn.esprit.studentmanagement;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class StudentServiceApplicationTests {

    @Autowired
    private MockMvc mvc;

    @Test
    void createsStudentWithFullDepartment() throws Exception {
        String body = """
                {"firstName":"Sami","lastName":"Ayari","email":"sami@example.com","department":{"idDepartment":1}}
                """;
        mvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idStudent").isNumber())
                .andExpect(jsonPath("$.department.name").value("Informatique"));
    }

    @Test
    void rejectsInvalidEmail() throws Exception {
        String body = """
                {"firstName":"Sami","lastName":"Ayari","email":"pas-un-email"}
                """;
        mvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unknownStudentReturns404() throws Exception {
        mvc.perform(get("/api/students/9999")).andExpect(status().isNotFound());
    }

    @Test
    void simulatedDatabaseFailureReturns503() throws Exception {
        mvc.perform(get("/api/students/simulation/DATABASE"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.code").value("DATABASE"));
    }
}

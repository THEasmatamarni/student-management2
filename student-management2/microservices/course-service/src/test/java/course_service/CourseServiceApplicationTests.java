package course_service;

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
class CourseServiceApplicationTests {

    @Autowired
    private MockMvc mvc;

    @Test
    void createsCourse() throws Exception {
        String body = """
                {"name":"Tests logiciels","code":"GL5-TL","credit":2}
                """;
        mvc.perform(post("/api/courses").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idCourse").isNumber());
    }

    @Test
    void rejectsCourseWithoutCredit() throws Exception {
        String body = """
                {"name":"Tests logiciels","code":"GL5-TL","credit":0}
                """;
        mvc.perform(post("/api/courses").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unknownCourseReturns404() throws Exception {
        mvc.perform(get("/api/courses/9999")).andExpect(status().isNotFound());
    }
}

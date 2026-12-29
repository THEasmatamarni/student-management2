package enrollment_service;

import enrollment_service.client.CourseClient;
import enrollment_service.client.FailureType;
import enrollment_service.client.RemoteCallException;
import enrollment_service.client.RemoteCourse;
import enrollment_service.client.RemoteInfo;
import enrollment_service.client.RemoteStudent;
import enrollment_service.client.StudentClient;
import enrollment_service.client.StudentGateway;
import enrollment_service.query.EnrollmentRepository;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Verifie la resilience et le CQRS avec la vraie configuration du config-repo. */
@SpringBootTest
@AutoConfigureMockMvc
class EnrollmentServiceApplicationTests {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private StudentGateway studentGateway;
    @Autowired
    private EnrollmentRepository enrollments;
    @Autowired
    private CircuitBreakerRegistry circuits;
    @MockitoBean
    private StudentClient studentClient;
    @MockitoBean
    private CourseClient courseClient;

    @BeforeEach
    void resetCircuits() {
        circuits.getAllCircuitBreakers().forEach(CircuitBreaker::reset);
    }

    @Test
    void retriesThreeTimesThenUsesFallback() {
        when(studentClient.findStudent(7L))
                .thenThrow(new RemoteCallException(FailureType.UNAVAILABLE, "panne", null));

        RemoteInfo info = studentGateway.find(7L);

        assertThat(info.available()).isFalse();
        assertThat(info.failure()).isEqualTo(FailureType.UNAVAILABLE);
        verify(studentClient, times(3)).findStudent(7L);
    }

    @Test
    void circuitOpensAfterRepeatedFailures() throws Exception {
        when(studentClient.simulate(eq("UNAVAILABLE"), anyInt()))
                .thenThrow(new RemoteCallException(FailureType.UNAVAILABLE, "panne", null));

        mvc.perform(get("/api/resilience/circuit-breaker"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].networkCalls").value(3))
                .andExpect(jsonPath("$[3].networkCalls").value(0))
                .andExpect(jsonPath("$[3].failure").value("CIRCUIT_OPEN"))
                .andExpect(jsonPath("$[3].circuitState").value("OPEN"));
    }

    @Test
    void enrollmentIsProjectedToTheReadModel() throws Exception {
        when(studentClient.findStudent(1L)).thenReturn(new RemoteStudent(1L, "Amal", "Ben Salah", "amal@example.com"));
        when(courseClient.findCourse(2L)).thenReturn(new RemoteCourse(2L, "DevOps", "GL5-DO"));

        mvc.perform(post("/api/enrollments").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\":1,\"courseId\":2}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.enrollmentId").isNotEmpty());

        // La lecture est mise a jour juste apres l'ecriture, pas en meme temps
        Instant limit = Instant.now().plus(Duration.ofSeconds(15));
        while (enrollments.count() == 0 && Instant.now().isBefore(limit)) {
            Thread.sleep(200);
        }
        assertThat(enrollments.findAll()).singleElement()
                .satisfies(e -> assertThat(e.toView().studentName()).isEqualTo("Amal Ben Salah"));
    }
}

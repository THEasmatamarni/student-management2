package enrollment_service.client;

import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Appel protege a student-service.
 * Le fallback est sur @Retry, l'annotation la plus externe : s'il etait sur @CircuitBreaker,
 * l'erreur serait cachee a @Retry et il n'y aurait jamais de nouvelle tentative.
 */
@Service
public class StudentGateway {

    private static final Logger log = LoggerFactory.getLogger(StudentGateway.class);

    private final StudentClient client;

    public StudentGateway(StudentClient client) {
        this.client = client;
    }

    @Retry(name = "studentService", fallbackMethod = "fallback")
    @CircuitBreaker(name = "studentService")
    @RateLimiter(name = "studentService")
    public RemoteInfo find(Long id) {
        RemoteStudent student;
        try {
            student = client.findStudent(id);
        } catch (FeignException e) {
            throw RemoteFailures.translate(e);
        }
        if (student == null || !id.equals(student.idStudent()) || student.lastName() == null) {
            throw new RemoteCallException(FailureType.CORRUPTED, "Étudiant incohérent", null);
        }
        return RemoteInfo.of(id, student.firstName() + " " + student.lastName());
    }

    /** L'element n'existe pas : ce n'est pas une panne, on transmet le 404. */
    @SuppressWarnings("unused")
    private RemoteInfo fallback(Long id, RemoteNotFoundException e) {
        throw e;
    }

    @SuppressWarnings("unused")
    private RemoteInfo fallback(Long id, Throwable t) {
        log.warn("Fallback student-service pour id={} : {}", id, t.toString());
        return RemoteInfo.unavailable(id, RemoteFailures.typeOf(t));
    }
}

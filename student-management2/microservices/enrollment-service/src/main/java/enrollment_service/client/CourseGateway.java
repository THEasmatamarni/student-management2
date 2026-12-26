package enrollment_service.client;

import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Appel protege a course-service.
 * Le fallback est sur @Retry, l'annotation la plus externe : s'il etait sur @CircuitBreaker,
 * l'erreur serait cachee a @Retry et il n'y aurait jamais de nouvelle tentative.
 */
@Service
public class CourseGateway {

    private static final Logger log = LoggerFactory.getLogger(CourseGateway.class);

    private final CourseClient client;

    public CourseGateway(CourseClient client) {
        this.client = client;
    }

    @Retry(name = "courseService", fallbackMethod = "fallback")
    @CircuitBreaker(name = "courseService")
    @RateLimiter(name = "courseService")
    public RemoteInfo find(Long id) {
        RemoteCourse course;
        try {
            course = client.findCourse(id);
        } catch (FeignException e) {
            throw RemoteFailures.translate(e);
        }
        if (course == null || !id.equals(course.idCourse()) || course.name() == null) {
            throw new RemoteCallException(FailureType.CORRUPTED, "Cours incohérent", null);
        }
        return RemoteInfo.of(id, course.name());
    }

    /** L'element n'existe pas : ce n'est pas une panne, on transmet le 404. */
    @SuppressWarnings("unused")
    private RemoteInfo fallback(Long id, RemoteNotFoundException e) {
        throw e;
    }

    @SuppressWarnings("unused")
    private RemoteInfo fallback(Long id, Throwable t) {
        log.warn("Fallback course-service pour id={} : {}", id, t.toString());
        return RemoteInfo.unavailable(id, RemoteFailures.typeOf(t));
    }
}

package enrollment_service.resilience;

import enrollment_service.client.FailureType;
import enrollment_service.client.RemoteCallException;
import enrollment_service.client.RemoteFailures;
import enrollment_service.client.RemoteStudent;
import enrollment_service.client.StudentClient;
import enrollment_service.client.WrongUrlClient;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicInteger;

/** Memes protections que StudentGateway, sur une instance "demo" separee des vrais appels. */
@Service
public class DemoGateway {

    public record Outcome(boolean fallback, FailureType failure, String message) {
    }

    private final StudentClient studentClient;
    private final WrongUrlClient wrongUrlClient;

    public DemoGateway(StudentClient studentClient, WrongUrlClient wrongUrlClient) {
        this.studentClient = studentClient;
        this.wrongUrlClient = wrongUrlClient;
    }

    /** @param calls compteur incremente a chaque appel reseau, donc a chaque tentative */
    @Retry(name = "demo", fallbackMethod = "fallback")
    @CircuitBreaker(name = "demo")
    @RateLimiter(name = "demo")
    public Outcome call(Scenario scenario, AtomicInteger calls) {
        int attempt = calls.incrementAndGet();
        RemoteStudent student;
        try {
            student = scenario == Scenario.NETWORK
                    ? wrongUrlClient.call()
                    : studentClient.simulate(scenario.name(), attempt);
        } catch (FeignException e) {
            throw RemoteFailures.translate(e);
        }
        if (student == null || student.idStudent() == null || student.lastName() == null) {
            throw new RemoteCallException(FailureType.CORRUPTED, "Réponse reçue, mais données incohérentes", null);
        }
        return new Outcome(false, null, "Réponse reçue : " + student.firstName() + " " + student.lastName());
    }

    @SuppressWarnings("unused")
    private Outcome fallback(Scenario scenario, AtomicInteger calls, Throwable t) {
        return new Outcome(true, RemoteFailures.typeOf(t), t.getMessage());
    }

    /** Limite a 5 appels par seconde. Renvoie false si l'appel est refuse. */
    @RateLimiter(name = "demoLimiter", fallbackMethod = "rejected")
    public boolean limitedCall() {
        return true;
    }

    @SuppressWarnings("unused")
    private boolean rejected(Throwable t) {
        return false;
    }
}

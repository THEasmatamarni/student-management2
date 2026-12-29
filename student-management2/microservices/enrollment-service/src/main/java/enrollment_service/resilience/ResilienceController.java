package enrollment_service.resilience;

import enrollment_service.client.StudentClient;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicInteger;

/** Lance les scenarios de panne et montre l'etat des protections. */
@RestController
@RequestMapping("/api/resilience")
public class ResilienceController {

    public record RateLimiterResult(int accepted, int rejected) {
    }

    public record CircuitStatus(String name, String state, float failureRate, int recordedCalls) {
    }

    private final DemoGateway gateway;
    private final StudentClient studentClient;
    private final CircuitBreakerRegistry circuits;

    public ResilienceController(DemoGateway gateway, StudentClient studentClient, CircuitBreakerRegistry circuits) {
        this.gateway = gateway;
        this.studentClient = studentClient;
        this.circuits = circuits;
    }

    @GetMapping("/scenarios/{scenario}")
    public ScenarioResult run(@PathVariable Scenario scenario) {
        // Chaque panne est montree seule : on repart d'un circuit ferme.
        // NORMAL garde l'etat courant, pour voir le circuit bloquer puis se refermer.
        if (scenario != Scenario.NORMAL) {
            demoCircuit().reset();
        }
        return execute(scenario);
    }

    /** 4 appels en panne de suite : le circuit s'ouvre et les derniers ne partent plus. */
    @GetMapping("/circuit-breaker")
    public List<ScenarioResult> openCircuit() {
        demoCircuit().reset();
        List<ScenarioResult> results = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            results.add(execute(Scenario.UNAVAILABLE));
        }
        return results;
    }

    /** 10 appels en rafale pour une limite de 5 par seconde. */
    @GetMapping("/rate-limiter")
    public RateLimiterResult rateLimiter() {
        int accepted = 0;
        for (int i = 0; i < 10; i++) {
            if (gateway.limitedCall()) {
                accepted++;
            }
        }
        return new RateLimiterResult(accepted, 10 - accepted);
    }

    /** 10 appels a student-service : combien pour chaque instance (port) ? */
    @GetMapping("/load-balancing")
    public Map<String, Integer> loadBalancing() {
        Map<String, Integer> callsByPort = new TreeMap<>();
        for (int i = 0; i < 10; i++) {
            callsByPort.merge(studentClient.instance().port(), 1, Integer::sum);
        }
        return callsByPort;
    }

    @GetMapping("/circuits")
    public List<CircuitStatus> circuits() {
        return circuits.getAllCircuitBreakers().stream()
                .map(cb -> new CircuitStatus(cb.getName(), cb.getState().name(),
                        cb.getMetrics().getFailureRate(), cb.getMetrics().getNumberOfBufferedCalls()))
                .sorted((a, b) -> a.name().compareTo(b.name()))
                .toList();
    }

    @PostMapping("/reset")
    public void reset() {
        demoCircuit().reset();
    }

    private ScenarioResult execute(Scenario scenario) {
        AtomicInteger calls = new AtomicInteger();
        long start = System.nanoTime();
        DemoGateway.Outcome outcome = gateway.call(scenario, calls);
        long durationMs = (System.nanoTime() - start) / 1_000_000;
        return new ScenarioResult(scenario, outcome.fallback(), outcome.failure(), outcome.message(),
                calls.get(), durationMs, demoCircuit().getState().name());
    }

    private CircuitBreaker demoCircuit() {
        return circuits.circuitBreaker("demo");
    }
}

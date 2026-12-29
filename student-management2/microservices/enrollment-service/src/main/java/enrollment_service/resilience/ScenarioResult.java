package enrollment_service.resilience;

import enrollment_service.client.FailureType;

/**
 * @param fallback     true si la reponse vient de la methode de secours
 * @param networkCalls nombre d'appels reellement partis (0 = circuit ouvert)
 */
public record ScenarioResult(Scenario scenario, boolean fallback, FailureType failure, String message,
                             int networkCalls, long durationMs, String circuitState) {
}

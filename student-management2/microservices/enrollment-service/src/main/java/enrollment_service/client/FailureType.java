package enrollment_service.client;

/** Les 5 types de defaillance de l'enonce, plus les 2 refus de Resilience4j. */
public enum FailureType {
    UNAVAILABLE,
    LATENCY,
    CORRUPTED,
    NETWORK,
    DATABASE,
    CIRCUIT_OPEN,
    RATE_LIMITED
}

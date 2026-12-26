package enrollment_service.resilience;

public enum Scenario {
    NORMAL,
    FLAKY,
    UNAVAILABLE,
    LATENCY,
    CORRUPTED,
    NETWORK,
    DATABASE
}

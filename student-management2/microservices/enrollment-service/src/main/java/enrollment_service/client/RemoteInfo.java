package enrollment_service.client;

/**
 * Donnee venant d'un autre service.
 * available = false : valeur de secours fournie par le fallback, failure indique pourquoi.
 */
public record RemoteInfo(Long id, String label, boolean available, FailureType failure) {

    public static RemoteInfo of(Long id, String label) {
        return new RemoteInfo(id, label, true, null);
    }

    public static RemoteInfo unavailable(Long id, FailureType failure) {
        return new RemoteInfo(id, "Indisponible", false, failure);
    }
}

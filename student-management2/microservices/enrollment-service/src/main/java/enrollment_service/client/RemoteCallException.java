package enrollment_service.client;

/** Echec d'un appel a un autre microservice, avec sa cause classee. */
public class RemoteCallException extends RuntimeException {

    private final FailureType type;

    public RemoteCallException(FailureType type, String message, Throwable cause) {
        super(message, cause);
        this.type = type;
    }

    public FailureType getType() {
        return type;
    }
}

package enrollment_service.client;

/** Reponse trop lente. Classe a part car on ne reessaie pas un service deja surcharge. */
public class RemoteTimeoutException extends RemoteCallException {

    public RemoteTimeoutException(Throwable cause) {
        super(FailureType.LATENCY, "Aucune réponse en moins de 5 secondes", cause);
    }
}

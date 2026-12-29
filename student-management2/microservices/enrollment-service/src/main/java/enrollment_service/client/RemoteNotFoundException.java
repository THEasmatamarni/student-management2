package enrollment_service.client;

/** 404 : l'autre service fonctionne, c'est la donnee qui n'existe pas. Ce n'est pas une panne. */
public class RemoteNotFoundException extends RuntimeException {

    public RemoteNotFoundException(String message) {
        super(message);
    }
}

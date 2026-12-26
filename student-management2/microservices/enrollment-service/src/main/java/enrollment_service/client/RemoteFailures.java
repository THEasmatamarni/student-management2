package enrollment_service.client;

import feign.FeignException;
import feign.codec.DecodeException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.ratelimiter.RequestNotPermitted;

import java.io.IOException;
import java.net.SocketTimeoutException;

/** Traduit les erreurs techniques de Feign en erreurs comprehensibles. */
public final class RemoteFailures {

    private RemoteFailures() {
    }

    public static RuntimeException translate(FeignException e) {
        if (e instanceof DecodeException) {
            return new RemoteCallException(FailureType.CORRUPTED, "Réponse illisible", e);
        }
        // "Read timed out" = service lent ; "Connect timed out" = adresse injoignable (cas suivant)
        if (e.getCause() instanceof SocketTimeoutException timeout
                && !String.valueOf(timeout.getMessage()).toLowerCase().contains("connect")) {
            return new RemoteTimeoutException(e);
        }
        if (e.getCause() instanceof IOException) {
            return new RemoteCallException(FailureType.NETWORK, "Connexion impossible : adresse ou port incorrect", e);
        }
        if (e.status() == 404) {
            return new RemoteNotFoundException("Élément introuvable dans le service distant");
        }
        if (e.contentUTF8().contains("\"DATABASE\"")) {
            return new RemoteCallException(FailureType.DATABASE, "La base de données du service distant est inaccessible", e);
        }
        return new RemoteCallException(FailureType.UNAVAILABLE, "Service distant indisponible (HTTP " + e.status() + ")", e);
    }

    /** Type de panne a partir de l'exception recue par une methode de fallback. */
    public static FailureType typeOf(Throwable t) {
        if (t instanceof RemoteCallException remote) {
            return remote.getType();
        }
        if (t instanceof CallNotPermittedException) {
            return FailureType.CIRCUIT_OPEN;
        }
        if (t instanceof RequestNotPermitted) {
            return FailureType.RATE_LIMITED;
        }
        return FailureType.UNAVAILABLE;
    }
}

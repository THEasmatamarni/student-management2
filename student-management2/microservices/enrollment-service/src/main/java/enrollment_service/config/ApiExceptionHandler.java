package enrollment_service.config;

import enrollment_service.client.RemoteNotFoundException;
import feign.FeignException;
import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.common.AxonException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.concurrent.CompletionException;

/** Transforme les exceptions en reponses JSON simples : {code, message}. */
@RestControllerAdvice
public class ApiExceptionHandler {

    public record ApiError(String code, String message) {
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiError> status(ResponseStatusException e) {
        return error(HttpStatus.valueOf(e.getStatusCode().value()), e.getReason());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> validation(MethodArgumentNotValidException e) {
        String message = e.getFieldErrors().stream()
                .map(field -> field.getField() + " : " + field.getDefaultMessage())
                .reduce((a, b) -> a + ", " + b)
                .orElse("Données invalides");
        return error(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(RemoteNotFoundException.class)
    public ResponseEntity<ApiError> remoteNotFound(RemoteNotFoundException e) {
        return error(HttpStatus.NOT_FOUND, "Étudiant ou cours introuvable");
    }

    /** Regle metier refusee par l'agregat. */
    @ExceptionHandler(CommandExecutionException.class)
    public ResponseEntity<ApiError> refused(CommandExecutionException e) {
        String message = e.getDetails().map(Object::toString).orElse("Commande refusée");
        return error(HttpStatus.CONFLICT, message);
    }

    /** Axon Server injoignable, ou service appele sans protection en panne. */
    @ExceptionHandler({AxonException.class, FeignException.class, CompletionException.class})
    public ResponseEntity<ApiError> infrastructure(RuntimeException e) {
        return error(HttpStatus.SERVICE_UNAVAILABLE, "Service technique indisponible : " + e.getMessage());
    }

    private static ResponseEntity<ApiError> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(new ApiError(status.name(), message));
    }
}

package enrollment_service.client;

/** Ce que renvoie student-service (les autres champs sont ignores). */
public record RemoteStudent(Long idStudent, String firstName, String lastName, String email) {
}

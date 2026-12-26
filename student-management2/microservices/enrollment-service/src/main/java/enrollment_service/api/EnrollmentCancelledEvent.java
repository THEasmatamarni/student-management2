package enrollment_service.api;

/** Fait passe : l'inscription est arretee. */
public record EnrollmentCancelledEvent(String enrollmentId, EnrollmentStatus status) {
}

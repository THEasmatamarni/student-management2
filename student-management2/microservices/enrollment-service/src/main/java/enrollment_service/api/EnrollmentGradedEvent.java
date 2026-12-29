package enrollment_service.api;

/** Fait passe : l'inscription est notee, donc terminee (COMPLETED ou FAILED). */
public record EnrollmentGradedEvent(String enrollmentId, double grade, EnrollmentStatus status) {
}

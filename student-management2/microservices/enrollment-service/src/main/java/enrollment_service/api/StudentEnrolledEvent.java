package enrollment_service.api;

import java.time.LocalDate;

/** Fait passe : l'etudiant est inscrit. Un evenement ne change jamais. */
public record StudentEnrolledEvent(String enrollmentId, Long studentId, String studentName,
                                   Long courseId, String courseName, LocalDate enrollmentDate) {
}

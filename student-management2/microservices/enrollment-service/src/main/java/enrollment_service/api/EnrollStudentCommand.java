package enrollment_service.api;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

/** Demande : inscrire un etudiant a un cours. */
public record EnrollStudentCommand(@TargetAggregateIdentifier String enrollmentId, Long studentId, String studentName,
                                   Long courseId, String courseName) {
}

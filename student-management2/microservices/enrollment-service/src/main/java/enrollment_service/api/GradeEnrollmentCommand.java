package enrollment_service.api;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

/** Demande : noter une inscription. */
public record GradeEnrollmentCommand(@TargetAggregateIdentifier String enrollmentId, double grade) {
}

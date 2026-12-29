package enrollment_service.api;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

/** Demande : arreter une inscription (DROPPED ou WITHDRAWN). */
public record CancelEnrollmentCommand(@TargetAggregateIdentifier String enrollmentId, EnrollmentStatus status) {
}

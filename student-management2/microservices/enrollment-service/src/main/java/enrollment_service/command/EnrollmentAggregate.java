package enrollment_service.command;

import enrollment_service.api.CancelEnrollmentCommand;
import enrollment_service.api.EnrollStudentCommand;
import enrollment_service.api.EnrollmentCancelledEvent;
import enrollment_service.api.EnrollmentGradedEvent;
import enrollment_service.api.EnrollmentStatus;
import enrollment_service.api.GradeEnrollmentCommand;
import enrollment_service.api.StudentEnrolledEvent;
import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import java.time.LocalDate;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

/**
 * Cote ecriture : verifie les regles metier.
 * CommandHandler = decide et publie un evenement. EventSourcingHandler = met a jour l'etat.
 * L'etat n'est pas lu dans MySQL : il est reconstruit en rejouant les evenements.
 */
@Aggregate
public class EnrollmentAggregate {

    private static final double PASSING_GRADE = 10;

    @AggregateIdentifier
    private String enrollmentId;
    private EnrollmentStatus status;

    protected EnrollmentAggregate() {
        // requis par Axon pour rejouer les evenements
    }

    @CommandHandler
    public EnrollmentAggregate(EnrollStudentCommand command) {
        apply(new StudentEnrolledEvent(command.enrollmentId(), command.studentId(), command.studentName(),
                command.courseId(), command.courseName(), LocalDate.now()));
    }

    @CommandHandler
    public void handle(GradeEnrollmentCommand command) {
        requireActive();
        if (command.grade() < 0 || command.grade() > 20) {
            throw refused("La note doit être comprise entre 0 et 20");
        }
        EnrollmentStatus result = command.grade() >= PASSING_GRADE
                ? EnrollmentStatus.COMPLETED
                : EnrollmentStatus.FAILED;
        apply(new EnrollmentGradedEvent(enrollmentId, command.grade(), result));
    }

    @CommandHandler
    public void handle(CancelEnrollmentCommand command) {
        requireActive();
        if (command.status() != EnrollmentStatus.DROPPED && command.status() != EnrollmentStatus.WITHDRAWN) {
            throw refused("Statut d'arrêt invalide : " + command.status());
        }
        apply(new EnrollmentCancelledEvent(enrollmentId, command.status()));
    }

    @EventSourcingHandler
    public void on(StudentEnrolledEvent event) {
        this.enrollmentId = event.enrollmentId();
        this.status = EnrollmentStatus.ACTIVE;
    }

    @EventSourcingHandler
    public void on(EnrollmentGradedEvent event) {
        this.status = event.status();
    }

    @EventSourcingHandler
    public void on(EnrollmentCancelledEvent event) {
        this.status = event.status();
    }

    private void requireActive() {
        if (status != EnrollmentStatus.ACTIVE) {
            throw refused("Inscription déjà terminée (" + status + ")");
        }
    }

    /** Le 3e parametre (details) garde le message intact quand l'erreur traverse Axon Server. */
    private static CommandExecutionException refused(String message) {
        return new CommandExecutionException(message, null, message);
    }
}

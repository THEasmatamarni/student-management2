package enrollment_service.command;

import enrollment_service.api.CancelEnrollmentCommand;
import enrollment_service.api.EnrollmentCancelledEvent;
import enrollment_service.api.EnrollmentGradedEvent;
import enrollment_service.api.EnrollmentStatus;
import enrollment_service.api.GradeEnrollmentCommand;
import enrollment_service.api.StudentEnrolledEvent;
import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

/** Regles metier, sous la forme : evenements passes, commande, resultat attendu. */
class EnrollmentAggregateTest {

    private static final StudentEnrolledEvent ENROLLED =
            new StudentEnrolledEvent("e1", 1L, "Amal Ben Salah", 2L, "DevOps", LocalDate.of(2026, 1, 5));

    private AggregateTestFixture<EnrollmentAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(EnrollmentAggregate.class);
    }

    @Test
    void gradeOfTenOrMoreCompletesTheEnrollment() {
        fixture.given(ENROLLED)
                .when(new GradeEnrollmentCommand("e1", 14))
                .expectEvents(new EnrollmentGradedEvent("e1", 14, EnrollmentStatus.COMPLETED));
    }

    @Test
    void gradeBelowTenFailsTheEnrollment() {
        fixture.given(ENROLLED)
                .when(new GradeEnrollmentCommand("e1", 8))
                .expectEvents(new EnrollmentGradedEvent("e1", 8, EnrollmentStatus.FAILED));
    }

    @Test
    void cancelledEnrollmentCannotBeGraded() {
        fixture.given(ENROLLED, new EnrollmentCancelledEvent("e1", EnrollmentStatus.WITHDRAWN))
                .when(new GradeEnrollmentCommand("e1", 14))
                .expectException(CommandExecutionException.class);
    }

    @Test
    void activeEnrollmentCanBeCancelled() {
        fixture.given(ENROLLED)
                .when(new CancelEnrollmentCommand("e1", EnrollmentStatus.DROPPED))
                .expectEvents(new EnrollmentCancelledEvent("e1", EnrollmentStatus.DROPPED));
    }
}

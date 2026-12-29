package enrollment_service.query;

import enrollment_service.api.EnrollmentCancelledEvent;
import enrollment_service.api.EnrollmentGradedEvent;
import enrollment_service.api.FindAllEnrollmentsQuery;
import enrollment_service.api.FindEnrollmentQuery;
import enrollment_service.api.StudentEnrolledEvent;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

/**
 * Projecteur : ecoute les evenements pour remplir MySQL (EventHandler),
 * et repond aux questions en lisant MySQL (QueryHandler).
 */
@Component
@ProcessingGroup("enrollment-projection")
public class EnrollmentProjector {

    private final EnrollmentRepository repository;

    public EnrollmentProjector(EnrollmentRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(StudentEnrolledEvent event) {
        repository.save(new EnrollmentEntity(event));
    }

    @EventHandler
    public void on(EnrollmentGradedEvent event) {
        repository.findById(event.enrollmentId()).ifPresent(enrollment -> {
            enrollment.grade(event.grade(), event.status());
            repository.save(enrollment);
        });
    }

    @EventHandler
    public void on(EnrollmentCancelledEvent event) {
        repository.findById(event.enrollmentId()).ifPresent(enrollment -> {
            enrollment.cancel(event.status());
            repository.save(enrollment);
        });
    }

    @QueryHandler
    public EnrollmentList handle(FindAllEnrollmentsQuery query) {
        return new EnrollmentList(repository.findAll().stream().map(EnrollmentEntity::toView).toList());
    }

    @QueryHandler
    public EnrollmentView handle(FindEnrollmentQuery query) {
        return repository.findById(query.enrollmentId()).map(EnrollmentEntity::toView).orElse(null);
    }
}

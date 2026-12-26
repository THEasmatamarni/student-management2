package enrollment_service.query;

import enrollment_service.api.FindAllEnrollmentsQuery;
import enrollment_service.api.FindEnrollmentQuery;
import enrollment_service.client.CourseGateway;
import enrollment_service.client.RemoteInfo;
import enrollment_service.client.StudentGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/** Cote lecture du CQRS : transforme les requetes HTTP en questions Axon. */
@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentQueryController {

    /** degraded = true si au moins un des deux services distants n'a pas repondu. */
    public record EnrollmentDetails(EnrollmentView enrollment, RemoteInfo student, RemoteInfo course,
                                    boolean degraded) {
    }

    public record EventRecord(long sequence, String type, Instant timestamp, Object payload) {
    }

    private final QueryGateway queries;
    private final EventStore eventStore;
    private final StudentGateway students;
    private final CourseGateway courses;

    public EnrollmentQueryController(QueryGateway queries, EventStore eventStore,
                                     StudentGateway students, CourseGateway courses) {
        this.queries = queries;
        this.eventStore = eventStore;
        this.students = students;
        this.courses = courses;
    }

    @GetMapping
    public CompletableFuture<List<EnrollmentView>> findAll() {
        return queries.query(new FindAllEnrollmentsQuery(), ResponseTypes.instanceOf(EnrollmentList.class))
                .thenApply(EnrollmentList::items);
    }

    @GetMapping("/{id}")
    public EnrollmentView findById(@PathVariable String id) {
        EnrollmentView view = queries
                .query(new FindEnrollmentQuery(id), ResponseTypes.instanceOf(EnrollmentView.class))
                .join();
        if (view == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Inscription introuvable : " + id);
        }
        return view;
    }

    /** Complete l'inscription avec les donnees actuelles des autres services (ou leur fallback). */
    @GetMapping("/{id}/details")
    public EnrollmentDetails details(@PathVariable String id) {
        EnrollmentView view = findById(id);
        RemoteInfo student = students.find(view.studentId());
        RemoteInfo course = courses.find(view.courseId());
        return new EnrollmentDetails(view, student, course, !student.available() || !course.available());
    }

    /** Historique complet : les evenements stockes, dans l'ordre. */
    @GetMapping("/{id}/events")
    public List<EventRecord> events(@PathVariable String id) {
        return eventStore.readEvents(id).asStream()
                .map(event -> new EventRecord(event.getSequenceNumber(),
                        event.getPayloadType().getSimpleName(), event.getTimestamp(), event.getPayload()))
                .toList();
    }
}

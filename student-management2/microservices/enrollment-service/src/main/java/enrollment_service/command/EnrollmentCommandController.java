package enrollment_service.command;

import enrollment_service.api.CancelEnrollmentCommand;
import enrollment_service.api.EnrollStudentCommand;
import enrollment_service.api.EnrollmentStatus;
import enrollment_service.api.GradeEnrollmentCommand;
import enrollment_service.client.CourseGateway;
import enrollment_service.client.RemoteInfo;
import enrollment_service.client.StudentGateway;
import enrollment_service.query.EnrollmentRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

/** Cote ecriture du CQRS : transforme les requetes HTTP en commandes Axon. */
@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentCommandController {

    public record EnrollRequest(@NotNull Long studentId, @NotNull Long courseId) {
    }

    public record GradeRequest(@NotNull @DecimalMin("0") @DecimalMax("20") Double grade) {
    }

    public record CancelRequest(@NotNull EnrollmentStatus status) {
    }

    public record EnrollmentCreated(String enrollmentId) {
    }

    private final CommandGateway commands;
    private final StudentGateway students;
    private final CourseGateway courses;
    private final EnrollmentRepository enrollments;

    public EnrollmentCommandController(CommandGateway commands, StudentGateway students,
                                       CourseGateway courses, EnrollmentRepository enrollments) {
        this.commands = commands;
        this.students = students;
        this.courses = courses;
        this.enrollments = enrollments;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EnrollmentCreated enroll(@Valid @RequestBody EnrollRequest request) {
        RemoteInfo student = requireAvailable(students.find(request.studentId()), "student-service");
        RemoteInfo course = requireAvailable(courses.find(request.courseId()), "course-service");

        if (enrollments.existsByStudentIdAndCourseIdAndStatus(
                request.studentId(), request.courseId(), EnrollmentStatus.ACTIVE)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cet étudiant est déjà inscrit à ce cours");
        }

        String id = UUID.randomUUID().toString();
        commands.sendAndWait(new EnrollStudentCommand(id, student.id(), student.label(), course.id(), course.label()));
        return new EnrollmentCreated(id);
    }

    @PutMapping("/{id}/grade")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void grade(@PathVariable String id, @Valid @RequestBody GradeRequest request) {
        requireExisting(id);
        commands.sendAndWait(new GradeEnrollmentCommand(id, request.grade()));
    }

    @PutMapping("/{id}/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@PathVariable String id, @Valid @RequestBody CancelRequest request) {
        requireExisting(id);
        commands.sendAndWait(new CancelEnrollmentCommand(id, request.status()));
    }

    /** On ne cree jamais une inscription avec une donnee de secours : mieux vaut refuser clairement. */
    private static RemoteInfo requireAvailable(RemoteInfo info, String service) {
        if (!info.available()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Inscription impossible pour le moment : " + service + " ne répond pas (" + info.failure() + ")");
        }
        return info;
    }

    private void requireExisting(String id) {
        if (!enrollments.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Inscription introuvable : " + id);
        }
    }
}

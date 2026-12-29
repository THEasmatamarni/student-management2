package enrollment_service.query;

import enrollment_service.api.EnrollmentStatus;
import enrollment_service.api.StudentEnrolledEvent;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

/** Modele de lecture : une ligne MySQL prete a afficher, mise a jour par les evenements. */
@Entity
@Table(name = "enrollment_view")
public class EnrollmentEntity {

    @Id
    private String enrollmentId;
    private Long studentId;
    private String studentName;
    private Long courseId;
    private String courseName;
    private LocalDate enrollmentDate;
    private Double grade;
    @Enumerated(EnumType.STRING)
    private EnrollmentStatus status;

    protected EnrollmentEntity() {
        // requis par JPA
    }

    public EnrollmentEntity(StudentEnrolledEvent event) {
        this.enrollmentId = event.enrollmentId();
        this.studentId = event.studentId();
        this.studentName = event.studentName();
        this.courseId = event.courseId();
        this.courseName = event.courseName();
        this.enrollmentDate = event.enrollmentDate();
        this.status = EnrollmentStatus.ACTIVE;
    }

    public void grade(double newGrade, EnrollmentStatus newStatus) {
        this.grade = newGrade;
        this.status = newStatus;
    }

    public void cancel(EnrollmentStatus newStatus) {
        this.status = newStatus;
    }

    public EnrollmentView toView() {
        return new EnrollmentView(enrollmentId, studentId, studentName, courseId, courseName,
                enrollmentDate, grade, status);
    }
}

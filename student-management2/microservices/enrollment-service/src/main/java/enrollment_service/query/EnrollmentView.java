package enrollment_service.query;

import enrollment_service.api.EnrollmentStatus;

import java.time.LocalDate;

public record EnrollmentView(String enrollmentId, Long studentId, String studentName, Long courseId,
                             String courseName, LocalDate enrollmentDate, Double grade, EnrollmentStatus status) {
}

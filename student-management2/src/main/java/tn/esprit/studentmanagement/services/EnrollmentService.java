package tn.esprit.studentmanagement.services;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.studentmanagement.entities.Enrollment;
import tn.esprit.studentmanagement.repositories.EnrollmentRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EnrollmentService implements IEnrollment {
    private final EnrollmentRepository enrollmentRepository;

    @Override
    public List<Enrollment> getAllEnrollments() {
        return enrollmentRepository.findAll();
    }

    @Override
    public Enrollment getEnrollmentById(Long id) {
        return enrollmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Enrollment not found: " + id));
    }

    @Override
    public Enrollment saveEnrollment(Enrollment enrollment) {
        enrollment.setIdEnrollment(null);
        return enrollmentRepository.save(enrollment);
    }

    @Override
    public Enrollment updateEnrollment(Long id, Enrollment data) {
        Enrollment enrollment = getEnrollmentById(id);
        enrollment.setEnrollmentDate(data.getEnrollmentDate());
        enrollment.setGrade(data.getGrade());
        enrollment.setStatus(data.getStatus());
        enrollment.setStudent(data.getStudent());
        enrollment.setCourse(data.getCourse());
        return enrollmentRepository.save(enrollment);
    }

    @Override
    public void deleteEnrollment(Long id) {
        enrollmentRepository.delete(getEnrollmentById(id));
    }
}

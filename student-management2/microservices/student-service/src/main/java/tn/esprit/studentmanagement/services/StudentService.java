package tn.esprit.studentmanagement.services;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.studentmanagement.entities.Department;
import tn.esprit.studentmanagement.entities.Student;
import tn.esprit.studentmanagement.repositories.StudentRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentService implements IStudentService {
    private final StudentRepository studentRepository;
    private final IDepartmentService departmentService;

    @Override
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    @Override
    public Student getStudentById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found: " + id));
    }

    @Override
    public Student saveStudent(Student student) {
        student.setIdStudent(null);
        student.setDepartment(resolveDepartment(student.getDepartment()));
        return studentRepository.save(student);
    }

    @Override
    public Student updateStudent(Long id, Student data) {
        Student student = getStudentById(id);
        student.setFirstName(data.getFirstName());
        student.setLastName(data.getLastName());
        student.setEmail(data.getEmail());
        student.setPhone(data.getPhone());
        student.setDateOfBirth(data.getDateOfBirth());
        student.setAddress(data.getAddress());
        student.setDepartment(resolveDepartment(data.getDepartment()));
        return studentRepository.save(student);
    }

    @Override
    public void deleteStudent(Long id) {
        Student student = getStudentById(id);
        studentRepository.delete(student);
    }

    /** Le client envoie seulement l'id du departement : on charge le departement complet. */
    private Department resolveDepartment(Department department) {
        if (department == null || department.getIdDepartment() == null) {
            return null;
        }
        return departmentService.getDepartmentById(department.getIdDepartment());
    }
}

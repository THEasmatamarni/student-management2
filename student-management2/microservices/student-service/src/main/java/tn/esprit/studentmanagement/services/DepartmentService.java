package tn.esprit.studentmanagement.services;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.studentmanagement.entities.Department;
import tn.esprit.studentmanagement.repositories.DepartmentRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DepartmentService implements IDepartmentService {
    private final DepartmentRepository departmentRepository;

    @Override
    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    @Override
    public Department getDepartmentById(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Department not found: " + id));
    }

    @Override
    public Department saveDepartment(Department department) {
        department.setIdDepartment(null);
        return departmentRepository.save(department);
    }

    @Override
    public Department updateDepartment(Long id, Department data) {
        Department department = getDepartmentById(id);
        department.setName(data.getName());
        department.setLocation(data.getLocation());
        department.setPhone(data.getPhone());
        department.setHead(data.getHead());
        return departmentRepository.save(department);
    }

    @Override
    public void deleteDepartment(Long id) {
        departmentRepository.delete(getDepartmentById(id));
    }
}

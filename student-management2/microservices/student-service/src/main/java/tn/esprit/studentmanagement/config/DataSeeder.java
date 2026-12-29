package tn.esprit.studentmanagement.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import tn.esprit.studentmanagement.entities.Department;
import tn.esprit.studentmanagement.entities.Student;
import tn.esprit.studentmanagement.repositories.DepartmentRepository;
import tn.esprit.studentmanagement.repositories.StudentRepository;

import java.time.LocalDate;
import java.util.List;

/** Donnees de demonstration, inserees seulement si la base est vide. */
@Component
@ConditionalOnProperty("app.seed")
public class DataSeeder implements CommandLineRunner {

    private final DepartmentRepository departments;
    private final StudentRepository students;

    public DataSeeder(DepartmentRepository departments, StudentRepository students) {
        this.departments = departments;
        this.students = students;
    }

    @Override
    public void run(String... args) {
        if (departments.count() > 0 || students.count() > 0) {
            return;
        }
        Department info = departments.save(
                new Department(null, "Informatique", "Bloc A", "71000001", "Mme Trabelsi", null));
        Department math = departments.save(
                new Department(null, "Mathématiques", "Bloc B", "71000002", "M. Gharbi", null));
        students.saveAll(List.of(
                new Student(null, "Amal", "Ben Salah", "amal@example.com", "20000001", LocalDate.of(2002, 3, 14), "Tunis", info),
                new Student(null, "Youssef", "Mejri", "youssef@example.com", "20000002", LocalDate.of(2001, 11, 2), "Ariana", info),
                new Student(null, "Nour", "Khelifi", "nour@example.com", "20000003", LocalDate.of(2003, 7, 21), "Ben Arous", math)));
    }
}

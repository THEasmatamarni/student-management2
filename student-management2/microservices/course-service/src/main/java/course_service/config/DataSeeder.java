package course_service.config;

import course_service.course.Course;
import course_service.course.CourseRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.List;

/** Donnees de demonstration, inserees seulement si la base est vide. */
@Component
@ConditionalOnProperty("app.seed")
public class DataSeeder implements CommandLineRunner {

    private final CourseRepository repository;

    public DataSeeder(CourseRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() == 0) {
            repository.saveAll(List.of(
                    new Course("Architecture des composants", "GL5-AC", 4, "Microservices avec Spring Cloud"),
                    new Course("DevOps", "GL5-DO", 3, "CI/CD, Docker et Kubernetes"),
                    new Course("Bases de données avancées", "GL5-BD", 3, "Optimisation et NoSQL")));
        }
    }
}

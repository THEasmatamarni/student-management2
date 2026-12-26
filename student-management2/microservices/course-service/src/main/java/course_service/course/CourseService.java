package course_service.course;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CourseService {

    private final CourseRepository repository;

    public CourseService(CourseRepository repository) {
        this.repository = repository;
    }

    public List<Course> findAll() {
        return repository.findAll();
    }

    public Course findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cours introuvable : " + id));
    }

    public Course create(Course course) {
        course.setIdCourse(null);
        return repository.save(course);
    }

    public Course update(Long id, Course data) {
        Course course = findById(id);
        course.setName(data.getName());
        course.setCode(data.getCode());
        course.setCredit(data.getCredit());
        course.setDescription(data.getDescription());
        return repository.save(course);
    }

    public void delete(Long id) {
        repository.delete(findById(id));
    }
}

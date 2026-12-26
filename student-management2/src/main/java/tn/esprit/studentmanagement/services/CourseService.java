package tn.esprit.studentmanagement.services;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.studentmanagement.entities.Course;
import tn.esprit.studentmanagement.repositories.CourseRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseService implements ICourseService {
    private final CourseRepository courseRepository;

    @Override
    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    @Override
    public Course getCourseById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found: " + id));
    }

    @Override
    public Course saveCourse(Course course) {
        course.setIdCourse(null);
        return courseRepository.save(course);
    }

    @Override
    public Course updateCourse(Long id, Course data) {
        Course course = getCourseById(id);
        course.setName(data.getName());
        course.setCode(data.getCode());
        course.setCredit(data.getCredit());
        course.setDescription(data.getDescription());
        return courseRepository.save(course);
    }

    @Override
    public void deleteCourse(Long id) {
        courseRepository.delete(getCourseById(id));
    }
}

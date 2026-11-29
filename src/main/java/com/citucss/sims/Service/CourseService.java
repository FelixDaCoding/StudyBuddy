package com.citucss.sims.Service;

import com.citucss.sims.Entity.Course;
import com.citucss.sims.Repository.CourseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.http.HttpStatus.*;

/** Use case: the admin manages the list of study subjects. */
@Service
@Transactional
public class CourseService {
    private final CourseRepository courses;
    private final AccessService access;

    public CourseService(CourseRepository courses, AccessService access) {
        this.courses = courses;
        this.access = access;
    }

    public List<Course> all() { return courses.findAllByOrderByCodeAsc(); }

    public Course add(Long me, String code, String name) {
        access.requireAdmin(me);
        if (code == null || code.isBlank() || name == null || name.isBlank())
            throw new ResponseStatusException(BAD_REQUEST, "Course code and name are required");
        String c = code.trim().toUpperCase();
        if (courses.existsByCodeIgnoreCase(c)) throw new ResponseStatusException(CONFLICT, "Course " + c + " already exists");
        Course course = new Course();
        course.code = c;
        course.name = name.trim();
        return courses.save(course);
    }

    public void delete(Long me, Long id) {
        access.requireAdmin(me);
        if (!courses.existsById(id)) throw new ResponseStatusException(NOT_FOUND, "Course not found");
        courses.deleteById(id);
    }

    public boolean exists(String code) { return code != null && courses.existsByCodeIgnoreCase(code.trim()); }
}

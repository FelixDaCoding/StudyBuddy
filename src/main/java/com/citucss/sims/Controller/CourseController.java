package com.citucss.sims.Controller;

import com.citucss.sims.Entity.Course;
import com.citucss.sims.Service.CourseService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/courses")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class CourseController {
    public record CourseBody(String code, String name) {}

    private final CourseService svc;

    public CourseController(CourseService svc) { this.svc = svc; }

    @GetMapping
    public List<Course> all() { return svc.all(); }

    @PostMapping
    public Course add(@RequestHeader("X-User-Id") Long me, @RequestBody CourseBody b) {
        return svc.add(me, b.code(), b.name());
    }

    @DeleteMapping("/{id}")
    public void delete(@RequestHeader("X-User-Id") Long me, @PathVariable Long id) { svc.delete(me, id); }
}

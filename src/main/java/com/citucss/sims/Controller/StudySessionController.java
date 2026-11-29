package com.citucss.sims.Controller;

import com.citucss.sims.Entity.StudySession;
import com.citucss.sims.Service.StudySessionService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/study-sessions")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class StudySessionController {
    public record StartBody(Long matchRequestId) {}

    private final StudySessionService svc;

    public StudySessionController(StudySessionService svc) { this.svc = svc; }

    @PostMapping
    public StudySession start(@RequestHeader("X-User-Id") Long me, @RequestBody StartBody b) {
        return svc.start(me, b.matchRequestId());
    }

    @GetMapping
    public List<StudySession> mine(@RequestHeader("X-User-Id") Long me) {
        return svc.mine(me);
    }

    @PostMapping("/{id}/end")
    public StudySession end(@RequestHeader("X-User-Id") Long me, @PathVariable Long id) {
        return svc.end(me, id);
    }
}
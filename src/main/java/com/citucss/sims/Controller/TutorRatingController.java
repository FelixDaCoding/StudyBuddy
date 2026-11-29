package com.citucss.sims.Controller;

import com.citucss.sims.Entity.TutorRating;
import com.citucss.sims.Service.TutorRatingService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/study-sessions/{sessionId}/rating")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class TutorRatingController {
    public record RatingBody(int rating, String reviewComment) {}

    private final TutorRatingService svc;

    public TutorRatingController(TutorRatingService svc) { this.svc = svc; }

    @GetMapping
    public TutorRating get(@PathVariable Long sessionId) {
        return svc.get(sessionId);
    }

    @PostMapping
    public TutorRating submit(@RequestHeader("X-User-Id") Long me, @PathVariable Long sessionId, @RequestBody RatingBody b) {
        return svc.submit(me, sessionId, b.rating(), b.reviewComment());
    }
}
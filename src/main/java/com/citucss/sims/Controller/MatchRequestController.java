package com.citucss.sims.Controller;

import com.citucss.sims.Entity.MatchRequest;
import com.citucss.sims.Service.MatchRequestService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/match-requests")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class MatchRequestController {
    public record SendBody(Long targetUserId) {}

    private final MatchRequestService svc;

    public MatchRequestController(MatchRequestService svc) { this.svc = svc; }

    @PostMapping
    public MatchRequest send(@RequestHeader("X-User-Id") Long me, @RequestBody SendBody b) {
        return svc.send(me, b.targetUserId());
    }

    @GetMapping("/suggestions")
    public List<MatchRequestService.Suggestion> suggestions(@RequestHeader("X-User-Id") Long me) {
        return svc.suggestions(me);
    }

    @GetMapping
    public List<MatchRequest> mine(@RequestHeader("X-User-Id") Long me) {
        return svc.myRequests(me);
    }

    @PostMapping("/{id}/accept")
    public MatchRequest accept(@RequestHeader("X-User-Id") Long me, @PathVariable Long id) {
        return svc.respond(me, id, true);
    }

    @PostMapping("/{id}/decline")
    public MatchRequest decline(@RequestHeader("X-User-Id") Long me, @PathVariable Long id) {
        return svc.respond(me, id, false);
    }
}
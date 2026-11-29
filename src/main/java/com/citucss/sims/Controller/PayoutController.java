package com.citucss.sims.Controller;

import com.citucss.sims.Entity.TutorPayout;
import com.citucss.sims.Service.PayoutService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/payouts")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class PayoutController {
    private final PayoutService svc;

    public PayoutController(PayoutService svc) { this.svc = svc; }

    @GetMapping
    public List<TutorPayout> mine(@RequestHeader("X-User-Id") Long me) { return svc.visibleTo(me); }

    @PostMapping("/{id}/paid")
    public TutorPayout markPaid(@RequestHeader("X-User-Id") Long me, @PathVariable Long id) { return svc.markPaid(me, id); }
}

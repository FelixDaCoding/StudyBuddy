package com.citucss.sims.Service;

import com.citucss.sims.Entity.TutorPayout;
import com.citucss.sims.Repository.TutorPayoutRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

import static org.springframework.http.HttpStatus.*;

@Service
@Transactional
public class PayoutService {
    private final TutorPayoutRepository payouts;
    private final AccessService access;

    public PayoutService(TutorPayoutRepository payouts, AccessService access) {
        this.payouts = payouts;
        this.access = access;
    }

    /** Admins see every payout; everyone else sees payouts for sessions they tutored. */
    public List<TutorPayout> visibleTo(Long me) {
        if (AccessService.isAdmin(access.user(me))) return payouts.findAll();
        return payouts.findBySessionMatchRequestTargetIdOrderByIdDesc(me);
    }

    public TutorPayout markPaid(Long me, Long id) {
        access.requireAdmin(me);
        TutorPayout p = payouts.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Payout not found"));
        if (p.payoutStatus == TutorPayout.Status.PAID) throw new ResponseStatusException(CONFLICT, "Already paid");
        p.payoutStatus = TutorPayout.Status.PAID;
        p.processedAt = Instant.now();
        return p;
    }
}

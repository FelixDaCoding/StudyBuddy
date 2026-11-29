package com.citucss.sims.Repository;

import com.citucss.sims.Entity.TutorPayout;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TutorPayoutRepository extends JpaRepository<TutorPayout, Long> {
    /** Payouts for sessions where this user was the tutor (the match request's target). */
    List<TutorPayout> findBySessionMatchRequestTargetIdOrderByIdDesc(Long tutorUserId);
}

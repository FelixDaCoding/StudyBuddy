package com.citucss.sims.Repository;

import com.citucss.sims.Entity.TutorRating;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TutorRatingRepository extends JpaRepository<TutorRating, Long> {
    boolean existsBySessionId(Long sessionId);
}
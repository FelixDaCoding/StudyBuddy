package com.citucss.sims.Repository;

import com.citucss.sims.Entity.TutorRating;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TutorRatingRepository extends JpaRepository<TutorRating, Long> {
    boolean existsBySessionId(Long sessionId);

    Optional<TutorRating> findBySessionId(Long sessionId);
}

package com.citucss.sims.Repository;

import com.citucss.sims.Entity.MatchRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MatchRequestRepository extends JpaRepository<MatchRequest, Long> {
    List<MatchRequest> findByRequesterIdOrTargetIdOrderByCreatedAtDesc(Long requesterId, Long targetId);

    boolean existsByStatusAndRequesterIdAndTargetId(MatchRequest.Status status, Long requesterId, Long targetId);
}
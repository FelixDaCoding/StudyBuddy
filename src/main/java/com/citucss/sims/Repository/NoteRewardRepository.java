package com.citucss.sims.Repository;

import com.citucss.sims.Entity.NoteReward;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface NoteRewardRepository extends JpaRepository<NoteReward, Long> {
    List<NoteReward> findByUserIdOrderByAwardedAtDesc(Long userId);

    /** Rows of [userId, fullName, totalPoints], highest first. */
    @Query("select r.user.id, r.user.fullName, sum(r.pointsAwarded) from NoteReward r "
         + "group by r.user.id, r.user.fullName order by sum(r.pointsAwarded) desc")
    List<Object[]> leaderboard();
}

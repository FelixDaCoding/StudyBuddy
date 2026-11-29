package com.citucss.sims.Repository;

import com.citucss.sims.Entity.StudySession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StudySessionRepository extends JpaRepository<StudySession, Long> {
    boolean existsByMatchRequestId(Long matchRequestId);

    List<StudySession> findByStudentIdOrMatchRequestTargetIdOrderByStartedAtDesc(Long studentId, Long tutorUserId);
}
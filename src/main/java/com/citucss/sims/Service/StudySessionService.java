package com.citucss.sims.Service;

import com.citucss.sims.Entity.MatchRequest;
import com.citucss.sims.Entity.StudySession;
import com.citucss.sims.Entity.TutorPayout;
import com.citucss.sims.Repository.MatchRequestRepository;
import com.citucss.sims.Repository.StudySessionRepository;
import com.citucss.sims.Repository.TutorPayoutRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.springframework.http.HttpStatus.*;

@Service
@Transactional
public class StudySessionService {
    private final StudySessionRepository sessions;
    private final MatchRequestRepository requests;
    private final TutorPayoutRepository payouts;
    private final BigDecimal hourlyRate;

    public StudySessionService(StudySessionRepository sessions, MatchRequestRepository requests,
                               TutorPayoutRepository payouts,
                               @Value("${tutoring.hourly-rate:100}") BigDecimal hourlyRate) {
        this.sessions = sessions;
        this.requests = requests;
        this.payouts = payouts;
        this.hourlyRate = hourlyRate;
    }

    public StudySession start(Long me, Long requestId) {
        MatchRequest r = requests.findById(requestId).orElseThrow(() -> err(NOT_FOUND, "Request not found"));
        if (!me.equals(r.requester.id) && !me.equals(r.target.id)) throw err(FORBIDDEN, "Not your match");
        if (r.status != MatchRequest.Status.ACCEPTED) throw err(CONFLICT, "Match must be accepted first");
        if (sessions.existsByMatchRequestId(requestId)) throw err(CONFLICT, "Session already started");

        StudySession s = new StudySession();
        s.matchRequest = r;
        s.student = r.requester;
        return sessions.save(s);
    }

    public StudySession end(Long me, Long sessionId) {
        StudySession s = sessions.findById(sessionId).orElseThrow(() -> err(NOT_FOUND, "Session not found"));
        if (!me.equals(s.student.id) && !me.equals(s.matchRequest.target.id)) throw err(FORBIDDEN, "Not your session");
        if (s.status != StudySession.Status.ACTIVE) throw err(CONFLICT, "Session already ended");
        s.status = StudySession.Status.ENDED;
        s.endedAt = Instant.now();

        TutorPayout p = new TutorPayout();
        p.session = s;
        long minutes = Duration.between(s.startedAt, s.endedAt).toMinutes();
        p.amount = hourlyRate.multiply(BigDecimal.valueOf(minutes)).divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
        payouts.save(p);
        return s;
    }

    public List<StudySession> mine(Long me) {
        return sessions.findByStudentIdOrMatchRequestTargetIdOrderByStartedAtDesc(me, me);
    }

    private static ResponseStatusException err(HttpStatus s, String msg) { return new ResponseStatusException(s, msg); }
}
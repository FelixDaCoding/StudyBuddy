package com.citucss.sims.Service;

import com.citucss.sims.Entity.StudySession;
import com.citucss.sims.Entity.TutorRating;
import com.citucss.sims.Repository.StudySessionRepository;
import com.citucss.sims.Repository.TutorRatingRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.*;

@Service
@Transactional
public class TutorRatingService {
    private final TutorRatingRepository ratings;
    private final StudySessionRepository sessions;

    public TutorRatingService(TutorRatingRepository ratings, StudySessionRepository sessions) {
        this.ratings = ratings;
        this.sessions = sessions;
    }

    public TutorRating submit(Long me, Long sessionId, int rating, String comment) {
        StudySession s = sessions.findById(sessionId).orElseThrow(() -> err(NOT_FOUND, "Session not found"));
        if (!me.equals(s.student.id)) throw err(FORBIDDEN, "Only the student can rate the tutor");
        if (s.status != StudySession.Status.ENDED) throw err(CONFLICT, "Session hasn't ended yet");
        if (rating < 1 || rating > 5) throw err(BAD_REQUEST, "Rating must be 1 to 5");
        if (ratings.existsBySessionId(sessionId)) throw err(CONFLICT, "Already rated");

        TutorRating r = new TutorRating();
        r.session = s;
        r.rating = rating;
        r.reviewComment = comment;
        return ratings.save(r);
    }

    /** The session's rating, or null if it hasn't been rated yet. */
    public TutorRating get(Long sessionId) {
        return ratings.findBySessionId(sessionId).orElse(null);
    }

    private static ResponseStatusException err(HttpStatus s, String msg) { return new ResponseStatusException(s, msg); }
}
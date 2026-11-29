package com.citucss.sims.Service;

import com.citucss.sims.Entity.MatchRequest;
import com.citucss.sims.Entity.User;
import com.citucss.sims.Repository.MatchRequestRepository;
import com.citucss.sims.Repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

import static org.springframework.http.HttpStatus.*;

@Service
@Transactional
public class MatchRequestService {
    private final MatchRequestRepository requests;
    private final UserRepository users;

    public MatchRequestService(MatchRequestRepository requests, UserRepository users) {
        this.requests = requests;
        this.users = users;
    }

    public MatchRequest send(Long me, Long targetId) {
        if (me.equals(targetId)) throw err(BAD_REQUEST, "You can't match with yourself");
        User mine = user(me);
        User target = user(targetId);
        if (requests.existsByStatusAndRequesterIdAndTargetId(MatchRequest.Status.PENDING, me, targetId)
         || requests.existsByStatusAndRequesterIdAndTargetId(MatchRequest.Status.PENDING, targetId, me))
            throw err(CONFLICT, "A pending request already exists between you two");

        MatchRequest r = new MatchRequest();
        r.requester = mine;
        r.target = target;
        r.matchScorePercentage = score(mine, target);
        return requests.save(r);
    }

    public MatchRequest respond(Long me, Long requestId, boolean accept) {
        MatchRequest r = requests.findById(requestId).orElseThrow(() -> err(NOT_FOUND, "Request not found"));
        if (!r.target.id.equals(me)) throw err(FORBIDDEN, "Only the target can respond");
        if (r.status != MatchRequest.Status.PENDING) throw err(CONFLICT, "Already " + r.status);
        r.status = accept ? MatchRequest.Status.ACCEPTED : MatchRequest.Status.DECLINED;
        return r;
    }

    public record Suggestion(User user, int score) {}

    /** The system matches students: everyone else ranked by match score, best first. */
    public List<Suggestion> suggestions(Long me) {
        User mine = user(me);
        List<Suggestion> out = new ArrayList<>();
        for (User u : users.findAll()) {
            if (u.id.equals(me) || "admin".equalsIgnoreCase(u.accountRole)) continue;
            out.add(new Suggestion(u, score(mine, u)));
        }
        out.sort((x, y) -> Integer.compare(y.score(), x.score()));
        return out;
    }

    public List<MatchRequest> myRequests(Long me) {
        return requests.findByRequesterIdOrTargetIdOrderByCreatedAtDesc(me, me);
    }

    /**
     * Match score out of 100: same study style (30) + overlapping availability (35)
     * + shared subjects (35). Overlap is measured against the smaller of the two sets.
     */
    public static int score(User a, User b) {
        int style = a.preferredStudyStyle != null && a.preferredStudyStyle.equalsIgnoreCase(b.preferredStudyStyle) ? 30 : 0;
        return style
             + overlap(slots(a.availabilitySchedule), slots(b.availabilitySchedule), 35)
             + overlap(slots(a.subjects), slots(b.subjects), 35);
    }

    private static int overlap(Set<String> a, Set<String> b, int weight) {
        if (a.isEmpty() || b.isEmpty()) return 0;
        Set<String> common = new HashSet<>(a);
        common.retainAll(b);
        return weight * common.size() / Math.min(a.size(), b.size());
    }

    private static Set<String> slots(String s) {
        Set<String> out = new HashSet<>();
        if (s == null) return out;
        for (String p : s.split(",")) if (!p.isBlank()) out.add(p.trim().toLowerCase());
        return out;
    }

    private User user(Long id) { return users.findById(id).orElseThrow(() -> err(NOT_FOUND, "User " + id + " not found")); }
    private static ResponseStatusException err(HttpStatus s, String msg) { return new ResponseStatusException(s, msg); }
}
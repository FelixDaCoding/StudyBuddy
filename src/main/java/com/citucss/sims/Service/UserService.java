package com.citucss.sims.Service;

import com.citucss.sims.Entity.User;
import com.citucss.sims.Repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.http.HttpStatus.*;

@Service
@Transactional
public class UserService {
    public record ProfileBody(String fullName, String email, String preferredStudyStyle,
                              String availabilitySchedule, String subjects) {}

    private final UserRepository users;

    public UserService(UserRepository users) { this.users = users; }

    /** Use case: the student registers to the application. */
    public User register(ProfileBody b) {
        if (b == null || blank(b.fullName()) || blank(b.email())) throw err(BAD_REQUEST, "Name and email are required");
        String email = b.email().trim();
        if (!email.contains("@")) throw err(BAD_REQUEST, "Enter a valid email");
        if (users.existsByEmailIgnoreCase(email)) throw err(CONFLICT, "That email is already registered");
        User u = new User();
        u.fullName = b.fullName().trim();
        u.email = email;
        u.preferredStudyStyle = b.preferredStudyStyle();
        u.availabilitySchedule = b.availabilitySchedule();
        u.subjects = b.subjects();
        u.accountRole = "student";
        return users.save(u);
    }

    public User login(String email) {
        if (blank(email)) throw err(BAD_REQUEST, "Email is required");
        return users.findByEmailIgnoreCase(email.trim()).orElseThrow(() -> err(NOT_FOUND, "No account with that email"));
    }

    /** Use case: the student updates their profile (only their own). */
    public User update(Long me, Long id, ProfileBody b) {
        if (!id.equals(me)) throw err(FORBIDDEN, "You can only edit your own profile");
        User u = users.findById(id).orElseThrow(() -> err(NOT_FOUND, "User not found"));
        if (!blank(b.fullName())) u.fullName = b.fullName().trim();
        if (!blank(b.email()) && !b.email().trim().equalsIgnoreCase(u.email)) {
            if (users.existsByEmailIgnoreCase(b.email().trim())) throw err(CONFLICT, "That email is already registered");
            u.email = b.email().trim();
        }
        u.preferredStudyStyle = b.preferredStudyStyle();
        u.availabilitySchedule = b.availabilitySchedule();
        u.subjects = b.subjects();
        return u;
    }

    public List<User> all() { return users.findAll(); }

    public User get(Long id) { return users.findById(id).orElseThrow(() -> err(NOT_FOUND, "User not found")); }

    private static boolean blank(String s) { return s == null || s.isBlank(); }
    private static ResponseStatusException err(HttpStatus s, String msg) { return new ResponseStatusException(s, msg); }
}

package com.citucss.sims.Service;

import com.citucss.sims.Entity.User;
import com.citucss.sims.Repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.*;

/** Looks up the caller (from the X-User-Id header) and checks roles. */
@Service
public class AccessService {
    private final UserRepository users;

    public AccessService(UserRepository users) { this.users = users; }

    public User user(Long id) {
        if (id == null) throw new ResponseStatusException(UNAUTHORIZED, "Please log in first");
        return users.findById(id).orElseThrow(() -> new ResponseStatusException(UNAUTHORIZED, "Please log in first"));
    }

    public static boolean isAdmin(User u) { return u != null && "admin".equalsIgnoreCase(u.accountRole); }

    public User requireAdmin(Long id) {
        User u = user(id);
        if (!isAdmin(u)) throw new ResponseStatusException(FORBIDDEN, "Admins only");
        return u;
    }
}

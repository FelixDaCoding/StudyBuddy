package com.citucss.sims.Controller;

import com.citucss.sims.Entity.User;
import com.citucss.sims.Service.UserService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class UserController {
    public record LoginBody(String email) {}

    private final UserService svc;

    public UserController(UserService svc) { this.svc = svc; }

    @PostMapping
    public User register(@RequestBody UserService.ProfileBody b) { return svc.register(b); }

    @PostMapping("/login")
    public User login(@RequestBody LoginBody b) { return svc.login(b.email()); }

    @GetMapping
    public List<User> all() { return svc.all(); }

    @GetMapping("/{id}")
    public User get(@PathVariable Long id) { return svc.get(id); }

    @PutMapping("/{id}")
    public User update(@RequestHeader("X-User-Id") Long me, @PathVariable Long id, @RequestBody UserService.ProfileBody b) {
        return svc.update(me, id, b);
    }
}

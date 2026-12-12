package com.ten.d4t2;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class ApiController {

    private final UserStore users;

    public ApiController(UserStore users) {
        this.users = users;
    }

    @GetMapping("/api/user/me")
    public Map<String, String> me(Authentication auth) {
        return Map.of("username", auth.getName());
    }

    @GetMapping("/api/admin/users")
    public List<Map<String, String>> allUsers() {
        // Password hashes are never returned
        return users.all().stream()
                .map(u -> Map.of("username", u.username(), "role", u.role().name()))
                .toList();
    }
}

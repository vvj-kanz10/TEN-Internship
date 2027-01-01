package com.attendance;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class AccountController {
    public record Credentials(
            @NotNull @Pattern(regexp = "[A-Za-z0-9_]{3,20}") String username,
            @NotNull @Size(min = 8, max = 64) String password) { }

    public record NewUser(
            @NotNull @Pattern(regexp = "[A-Za-z0-9_]{3,20}") String username,
            @NotNull @Size(min = 8, max = 64) String password,
            @NotNull Role role) { }

    private record Account(String passwordHash, Role role) { }

    private static final Logger log = LoggerFactory.getLogger(AccountController.class);
    private final Map<String, Account> accounts = new ConcurrentHashMap<>();
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AccountController(PasswordEncoder encoder, JwtService jwt,
                             @Value("${app.admin.password}") String adminPassword) {
        this.encoder = encoder;
        this.jwt = jwt;
        if (adminPassword.isBlank()) {
            byte[] random = new byte[12];
            new SecureRandom().nextBytes(random);
            adminPassword = Base64.getUrlEncoder().encodeToString(random);
            log.warn("Generated admin password (username: admin): {}", adminPassword);
        }
        accounts.put("admin", new Account(encoder.encode(adminPassword), Role.ADMIN));
    }

    @PostMapping("/api/users")
    @ResponseStatus(HttpStatus.CREATED)
    public void create(@Valid @RequestBody NewUser user) {
        Account account = new Account(encoder.encode(user.password()), user.role());
        if (accounts.putIfAbsent(user.username(), account) != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "username taken");
        }
    }

    @PostMapping("/auth/login")
    public Map<String, String> login(@Valid @RequestBody Credentials c) {
        Account account = accounts.get(c.username());
        if (account == null || !encoder.matches(c.password(), account.passwordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "wrong username or password");
        }
        return Map.of("token", jwt.create(c.username(), account.role()));
    }
}

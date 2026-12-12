package com.ten.d4t2;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    public record RegisterRequest(
            @NotNull @Pattern(regexp = "[A-Za-z0-9_]{3,20}") String username,
            @NotNull @Pattern(regexp = "[!-~]{8,64}") String password) {
    }

    public record LoginRequest(
            @NotBlank @Size(max = 20) String username,
            @NotBlank @Size(max = 64) String password) {
    }

    private final UserStore users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthController(UserStore users, PasswordEncoder encoder, JwtService jwt) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> register(@Valid @RequestBody RegisterRequest request) {
        // The role is fixed here, so nobody can register themselves as admin
        AppUser user = new AppUser(request.username(),
                encoder.encode(request.password()), Role.USER);
        if (!users.add(user)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username taken");
        }
        return Map.of("message", "Registered " + user.username());
    }

    @PostMapping("/login")
    public Map<String, String> login(@Valid @RequestBody LoginRequest request) {
        AppUser user = users.find(request.username())
                .filter(u -> encoder.matches(request.password(), u.passwordHash()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Wrong username or password"));
        return Map.of("token", jwt.createToken(user.username()));
    }
}

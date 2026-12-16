package org.example.d8t2;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    public record RegisterRequest(
            @NotNull @Pattern(regexp = "[A-Za-z0-9_]{3,20}") String username,
            @NotNull @Pattern(regexp = "[!-~]{8,64}") String password) {
    }

    public record LoginRequest(
            @NotBlank @Size(max = 20) String username,
            @NotBlank @Size(max = 64) String password) {
    }

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthController(UserRepository users, PasswordEncoder encoder, JwtService jwt) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> register(@Valid @RequestBody RegisterRequest r) {
        String username = r.username().toLowerCase(Locale.ROOT);
        if (users.existsByUsername(username)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username taken");
        }
        // The role is fixed here, so nobody can register as a librarian.
        users.save(new AppUser(username, encoder.encode(r.password()), Role.MEMBER));
        return Map.of("username", username);
    }

    @PostMapping("/login")
    public Map<String, String> login(@Valid @RequestBody LoginRequest r) {
        AppUser user = users.findByUsername(r.username().toLowerCase(Locale.ROOT))
                .filter(u -> encoder.matches(r.password(), u.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Wrong username or password"));
        return Map.of("token", jwt.createToken(user.getUsername()));
    }
}

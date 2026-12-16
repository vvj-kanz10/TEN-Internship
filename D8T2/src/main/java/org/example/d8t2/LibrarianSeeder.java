package org.example.d8t2;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Creates the first librarian account when the app starts. */
@Component
public class LibrarianSeeder implements ApplicationRunner {
    private static final Logger LOG = LoggerFactory.getLogger(LibrarianSeeder.class);

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String password;

    public LibrarianSeeder(UserRepository users, PasswordEncoder encoder,
                           @Value("${app.librarian.password}") String password) {
        this.users = users;
        this.encoder = encoder;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (users.existsByUsername("librarian")) {
            return;
        }
        String chosen = password;
        if (chosen.isBlank()) {
            chosen = UUID.randomUUID().toString();
            LOG.warn("LIBRARIAN_PASSWORD not set. Temporary librarian password: {}", chosen);
        }
        users.save(new AppUser("librarian", encoder.encode(chosen), Role.LIBRARIAN));
    }
}

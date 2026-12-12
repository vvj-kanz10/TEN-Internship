package com.ten.d4t2;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** In-memory user storage, seeded with one admin. */
@Component
public class UserStore {

    private final Map<String, AppUser> users = new ConcurrentHashMap<>();

    public UserStore(PasswordEncoder encoder,
                     @Value("${app.admin.password}") String adminPassword) {
        add(new AppUser("admin", encoder.encode(adminPassword), Role.ADMIN));
    }

    /** Returns false if the username is already taken. */
    public boolean add(AppUser user) {
        return users.putIfAbsent(key(user.username()), user) == null;
    }

    public Optional<AppUser> find(String username) {
        return Optional.ofNullable(users.get(key(username)));
    }

    public List<AppUser> all() {
        return List.copyOf(users.values());
    }

    private static String key(String username) {
        return username.toLowerCase(Locale.ROOT);
    }
}

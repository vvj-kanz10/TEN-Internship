package com.hospital.service;

import com.hospital.security.JwtService;
import com.hospital.security.Role;
import com.hospital.security.UserAccount;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthService {
    private final Map<String, UserAccount> users = new ConcurrentHashMap<>();
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public String register(String username, String rawPassword, Role role) {
        String key = username.trim().toLowerCase();
        if (users.containsKey(key)) {
            throw new IllegalStateException("Username already exists");
        }
        UserAccount account = new UserAccount(key, passwordEncoder.encode(rawPassword), role);
        users.put(key, account);
        return jwtService.generateToken(account.username(), account.role());
    }

    public String login(String username, String rawPassword) {
        String key = username.trim().toLowerCase();
        UserAccount account = users.get(key);
        if (account == null || !passwordEncoder.matches(rawPassword, account.passwordHash())) {
            throw new SecurityException("Invalid credentials");
        }
        return jwtService.generateToken(account.username(), account.role());
    }
}

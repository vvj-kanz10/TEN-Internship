package com.hospital.security;

public record UserAccount(String username, String passwordHash, Role role) {}

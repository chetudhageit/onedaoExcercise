package com.onedao.exercise.model;

import java.time.Instant;

/** In-memory user record. */
public class User {
    private final String username;
    private final String email;
    private final String passwordHash;
    private final UserType userType;
    private final String country;
    private final Instant createdAt = Instant.now();
    private volatile boolean verified;

    public User(String username, String email, String passwordHash, UserType userType, String country) {
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.userType = userType;
        this.country = country;
    }

    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public UserType getUserType() { return userType; }
    public String getCountry() { return country; }
    public Instant getCreatedAt() { return createdAt; }
    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }
}

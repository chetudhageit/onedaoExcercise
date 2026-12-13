package com.onedao.exercise.dto;

import com.onedao.exercise.model.User;
import java.time.Instant;

public record UserResponse(String username, String email, String userType, String country, boolean verified, Instant createdAt) {
    public static UserResponse from(User u) {
        return new UserResponse(u.getUsername(), u.getEmail(), u.getUserType().name(), u.getCountry(), u.isVerified(), u.getCreatedAt());
    }
}

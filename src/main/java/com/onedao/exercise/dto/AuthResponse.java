package com.onedao.exercise.dto;

public record AuthResponse(String token, String tokenType, long expiresInSeconds, String username, String userType) {
}

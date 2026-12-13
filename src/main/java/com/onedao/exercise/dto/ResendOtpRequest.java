package com.onedao.exercise.dto;

import jakarta.validation.constraints.NotBlank;

public record ResendOtpRequest(@NotBlank(message = "Username is required") String username) {
}

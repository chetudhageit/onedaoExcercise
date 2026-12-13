package com.onedao.exercise.dto;

import com.onedao.exercise.model.UserType;
import jakarta.validation.constraints.*;

public record SignupRequest(
        @NotBlank(message = "Username is required")
        @Pattern(regexp = "^[A-Za-z][A-Za-z0-9_]{3,19}$",
                message = "Username must be 4-20 characters, start with a letter and contain only letters, digits or underscore")
        String username,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be a valid email address")
        @Size(max = 100, message = "Email must be at most 100 characters")
        String email,

        @NotBlank(message = "Password is required")
        @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9])\\S{8,64}$",
                message = "Password must be 8-64 characters with no spaces and include an uppercase letter, a lowercase letter, a digit and a special character")
        String password,

        @NotNull(message = "User type is required (ADMIN or USER)")
        UserType userType) {
}

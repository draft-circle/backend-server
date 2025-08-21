package com.writerbubble.draftcircle.dtos.auth;

import com.writerbubble.draftcircle.enums.UserRole;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UserRegisterDto(
    String email,
    String username,

    @NotNull(message = "Password is required")
    @Size(min = 14, max = 64, message = "Password must be between 14 and 64 characters")
    @Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*()])[A-Za-z\\d!@#$%^&*()]{14,64}$",
        message = "Password must contain uppercase, lowercase, digit, and special character"
    )
    String password,

    LocalDate dateOfBirth,

    @NotNull(message = "Role is required.")
    UserRole role
) {
    // Default value handling for role if you want to mimic "NORMAL" as default
    public UserRegisterDto {
        if (role == null) {
            role = UserRole.NORMAL;
        }
    }
}

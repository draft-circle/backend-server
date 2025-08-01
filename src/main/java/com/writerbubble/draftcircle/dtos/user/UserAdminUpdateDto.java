package com.writerbubble.draftcircle.dtos.user;

import com.writerbubble.draftcircle.enums.UserRole;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class UserAdminUpdateDto {
    private String email;
    private String username;

    @NotNull(message = "Password is required")
    @Size(min = 14, max = 64, message = "Password must be between 14 and 64 characters")
    @Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*()])[A-Za-z\\d!@#$%^&*()]{14,64}$",
        message = "Password must contain uppercase, lowercase, digit, and special character"
    )
    private String password;
    private LocalDate dateOfBirth;
    @NotNull(message = "Role is required.")
    private UserRole role = UserRole.NORMAL;
    private boolean active;

    public UserAdminUpdateDto() {
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}

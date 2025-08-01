package com.writerbubble.draftcircle.dtos.user;

import com.writerbubble.draftcircle.enums.UserRole;


import java.time.LocalDate;

/**
 * <p>Used to show the detail of a user</p>
 * <p>Practically the same as UserDto but omit the password</p>
 */
public class UserDetailDto {
    private String email;
    private String username;

    private LocalDate dateOfBirth;
    private UserRole role = UserRole.NORMAL;

    public UserDetailDto() {
    }

    public UserDetailDto(String email, String username, LocalDate dateOfBirth, UserRole role) {
        this.email = email;
        this.username = username;
        this.dateOfBirth = dateOfBirth;
        this.role = role;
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

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }
}

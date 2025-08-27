package com.writerbubble.draftcircle.dtos.user;

import com.writerbubble.draftcircle.enums.UserRole;

import java.time.LocalDate;

public record UserUpdateDto(String username, String email, String password, LocalDate dateOfBirth, UserRole role) {
}

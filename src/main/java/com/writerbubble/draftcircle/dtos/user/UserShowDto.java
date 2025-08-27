package com.writerbubble.draftcircle.dtos.user;

import com.writerbubble.draftcircle.enums.UserRole;

import java.time.LocalDate;

public record UserShowDto(Long id, String username, String email, LocalDate dateOfBirth, UserRole role) {
}

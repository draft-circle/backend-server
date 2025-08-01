package com.writerbubble.draftcircle.services.users;

import com.writerbubble.draftcircle.dtos.user.UserAdminUpdateDto;
import com.writerbubble.draftcircle.dtos.user.UserDetailDto;
import com.writerbubble.draftcircle.models.users.User;
import com.writerbubble.draftcircle.repositories.users.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Objects;


/**
 * <p>Business unit for admins when they need to handle users</p>
 */
@Service
public class AdminManagementService {
    private final Clock clock;
    private final UserRepository userRepository;

    public AdminManagementService(Clock clock, UserRepository userRepository) {
        this.clock = clock;
        this.userRepository = userRepository;
    }

    public Page<UserDetailDto> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable)
            .map(this::toDetailDto);
    }

    @Transactional
    public UserDetailDto updateUserById(Long id, UserAdminUpdateDto adminUpdateRequest, String currentUsername) {
        User target = userRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + id));
        User current = userRepository.findByUsername(currentUsername)
            .orElseThrow(() -> new IllegalArgumentException("Current user not found: " + currentUsername));

        // Prevent self-demotion
        if (Objects.equals(target.getId(), current.getId())) {
            if (adminUpdateRequest.getRole() != null && !adminUpdateRequest.getRole().equals(target.getRole())) {
                throw new IllegalStateException("Cannot change your own role via this endpoint.");
            }
        }

        // Apply updates if present
        if (adminUpdateRequest.getEmail() != null) {
            target.setEmail(adminUpdateRequest.getEmail());
        }
        if (adminUpdateRequest.getUsername() != null) {
            target.setUsername(adminUpdateRequest.getUsername());
        }
        if (adminUpdateRequest.getRole() != null) {
            target.setRole(adminUpdateRequest.getRole());
        }
        if (adminUpdateRequest.isActive()) {
            target.setDeactivatedAt(null);
        } else {
            target.setDeactivatedAt(LocalDateTime.now(clock));
        }

        userRepository.save(target);
        return toDetailDto(target);
    }

    public void deleteUser(Long id, String currentUsername) {
        User toDelete = userRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + id));
        User current = userRepository.findByUsername(currentUsername)
            .orElseThrow(() -> new IllegalArgumentException("Current user not found: " + currentUsername));

        // Prevent deleting self
        if (Objects.equals(toDelete.getId(), current.getId())) {
            throw new IllegalStateException("Users cannot delete themselves via this endpoint.");
        }

        // Soft delete
        toDelete.setActive(false);
        toDelete.setDeactivatedAt(LocalDateTime.now(clock));
        userRepository.save(toDelete);
    }

    public void deactivateUser(String username) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));
        user.setActive(false);
        user.setDeactivatedAt(LocalDateTime.now(clock));
        userRepository.save(user);
    }

    public void reactivateUser(Long id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + id));
        user.setActive(true);
        user.setDeactivatedAt(null);
        userRepository.save(user);
    }

    private UserDetailDto toDetailDto(User user) {
        return new UserDetailDto(
            user.getEmail(),
            user.getUsername(),
            user.getDateOfBirth(),
            user.getRole()
        );
    }
}


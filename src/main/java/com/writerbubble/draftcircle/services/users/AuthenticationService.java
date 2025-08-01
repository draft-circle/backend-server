package com.writerbubble.draftcircle.services.users;

import com.writerbubble.draftcircle.models.users.User;
import com.writerbubble.draftcircle.repositories.users.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;

import org.springframework.validation.annotation.Validated;

/**
 * <p>Service handling user creation and login.</p>
 */
@Service
@Validated
public class AuthenticationService {
    private final Clock clock;
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthenticationService(Clock clock,
                                 UserRepository userRepository,
                                 BCryptPasswordEncoder passwordEncoder) {
        this.clock = clock;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean checkPassword(String rawPassword, String hashedPassword) {
        return passwordEncoder.matches(rawPassword, hashedPassword);
    }

    public void updateLastSeen(String username) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));
        user.setLastSeenAt(LocalDateTime.now(clock));
        userRepository.save(user);
    }

    public void logoutUser(String username) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));
        try {
            user.setOnline(false);
        } catch (NoSuchMethodError ignored) {
            // if model doesn't have online/explicit status, skip
        }
        userRepository.save(user);
    }
}

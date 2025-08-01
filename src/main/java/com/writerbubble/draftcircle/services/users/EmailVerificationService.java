package com.writerbubble.draftcircle.services.users;

import com.writerbubble.draftcircle.dtos.user.UserDetailDto;
import com.writerbubble.draftcircle.dtos.user.UserDto;
import com.writerbubble.draftcircle.models.users.AuthorProfile;
import com.writerbubble.draftcircle.models.users.User;
import com.writerbubble.draftcircle.models.users.UserPreferences;
import com.writerbubble.draftcircle.repositories.users.UserRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;


/**
 * <p>Service handling email verification for new users</p>
 */
@Service
public class EmailVerificationService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public EmailVerificationService(UserRepository userRepository,
                                    BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserDetailDto registerUser(@Valid UserDto userDTO) {
        String hashedPassword = passwordEncoder.encode(userDTO.getPassword());

        User user = new User(
            userDTO.getEmail(),
            userDTO.getUsername(),
            hashedPassword,
            userDTO.getDateOfBirth(),
            userDTO.getRole()
        );

        String token = UUID.randomUUID().toString();
        user.setEmailVerificationToken(token);
        user.setActive(false);
        user.setEmailVerified(false);

        userRepository.save(user);

        return new UserDetailDto(
            user.getEmail(),
            user.getUsername(),
            user.getDateOfBirth(),
            user.getRole()
        );
    }

    @Transactional
    public void activateUser(String token) {
        User user = userRepository.findByEmailVerificationToken(token)
            .orElseThrow(() -> new IllegalArgumentException("Invalid or expired verification token"));

        if (user.isEmailVerified()) {
            throw new IllegalStateException("User already verified.");
        }

        user.setEmailVerified(true);
        user.setActive(true);
        user.setDeactivatedAt(null);
        user.setEmailVerificationToken(null);

        // AuthorProfile
        AuthorProfile authorProfile = new AuthorProfile();
        authorProfile.setUser(user);
        user.setAuthorProfile(authorProfile);

        // Preferences
        UserPreferences preferences = new UserPreferences();
        preferences.setUser(user);
        user.setUserPreferences(preferences);

        userRepository.save(user);
    }
}

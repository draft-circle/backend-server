package com.writerbubble.draftcircle.services.users;

import com.writerbubble.draftcircle.dtos.user.UserDetailDto;
import com.writerbubble.draftcircle.dtos.user.UserDto;
import com.writerbubble.draftcircle.models.users.User;
import com.writerbubble.draftcircle.models.users.UserPreferences;
import com.writerbubble.draftcircle.repositories.users.UserPreferencesRepository;
import com.writerbubble.draftcircle.repositories.users.UserRepository;
import jakarta.validation.Valid;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.Period;


/**
 * <p>Business class managing the current user's personal profile</p>
 */
@Service
public class UserProfileService {
    private final Clock clock;
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final UserPreferencesRepository userPreferencesRepository;

    public UserProfileService(Clock clock,
                              UserRepository userRepository,
                              BCryptPasswordEncoder passwordEncoder,
                              UserPreferencesRepository userPreferencesRepository) {
        this.clock = clock;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.userPreferencesRepository = userPreferencesRepository;
    }

    public UserDetailDto getUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));
        return toDetailDto(user);
    }

    public UserDetailDto getUserById(Long id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + id));
        return toDetailDto(user);
    }

    public UserDetailDto updateUserProfile(String username, @Valid UserDto userUpdateDto) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));

        // Only update password if provided
        if (userUpdateDto.getPassword() != null && !userUpdateDto.getPassword().isBlank()) {
            String hashedPassword = passwordEncoder.encode(userUpdateDto.getPassword());
            user.setPassword(hashedPassword);
        }

        user.setEmail(userUpdateDto.getEmail());
        user.setUsername(userUpdateDto.getUsername());
        user.setDateOfBirth(userUpdateDto.getDateOfBirth());
        user.setRole(userUpdateDto.getRole());

        userRepository.save(user);
        return toDetailDto(user);
    }

    public void saveUserPreferences(UserPreferences preferences) {
        if (preferences.getUser() != null && isUserMinor(preferences.getUser())) {
            preferences.setAllowExplicit(false);
        }
        userPreferencesRepository.save(preferences);
    }

    private UserDetailDto toDetailDto(User user) {
        return new UserDetailDto(
            user.getEmail(),
            user.getUsername(),
            user.getDateOfBirth(),
            user.getRole()
        );
    }

    private boolean isUserMinor(User user) {
        return Period.between(user.getDateOfBirth(), LocalDate.now(clock)).getYears() < 18;
    }

    // TODO: add more UserPreferences methods
}

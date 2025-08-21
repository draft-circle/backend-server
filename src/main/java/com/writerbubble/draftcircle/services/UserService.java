package com.writerbubble.draftcircle.services;


import com.writerbubble.draftcircle.dtos.user.UserAdminUpdateDto;
import com.writerbubble.draftcircle.dtos.user.UserDetailDto;
import com.writerbubble.draftcircle.dtos.user.UserDto;
import com.writerbubble.draftcircle.models.users.UserPreferences;
import com.writerbubble.draftcircle.services.users.AdminManagementService;
import com.writerbubble.draftcircle.services.users.AuthenticationService;
import com.writerbubble.draftcircle.services.users.EmailVerificationService;
import com.writerbubble.draftcircle.services.users.UserProfileService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class UserService {
    private final EmailVerificationService emailVerificationService;
    private final AuthenticationService authenticationService;
    private final UserProfileService userProfileService;
    private final AdminManagementService adminManagementService;

    public UserService(EmailVerificationService emailVerificationService,
                       AuthenticationService authenticationService,
                       UserProfileService userProfileService,
                       AdminManagementService adminManagementService) {
        this.emailVerificationService = emailVerificationService;
        this.authenticationService = authenticationService;
        this.userProfileService = userProfileService;
        this.adminManagementService = adminManagementService;
    }

    // EmailVerificationService delegated methods
    public UserDetailDto registerUser(@Valid UserDto userDTO) {
        return emailVerificationService.registerUser(userDTO);
    }

    public void activateUser(String token) {
        emailVerificationService.activateUser(token);
    }

    // AuthenticationService delegated methods
    public boolean checkPassword(String rawPassword, String hashedPassword) {
        return authenticationService.checkPassword(rawPassword, hashedPassword);
    }

    public void updateLastSeen(String username) {
        authenticationService.updateLastSeen(username);
    }

    public void logoutUser(String username) {
        authenticationService.logoutUser(username);
    }

    // UserProfileService delegated methods
    public UserDetailDto getUserByUsername(String username) {
        return userProfileService.getUserByUsername(username);
    }

    public UserDetailDto getUserById(Long id) {
        return userProfileService.getUserById(id);
    }

    public UserDetailDto updateUserProfile(String username, @Valid UserDto userUpdateDto) {
        return userProfileService.updateUserProfile(username, userUpdateDto);
    }

    public void saveUserPreferences(UserPreferences preferences) {
        userProfileService.saveUserPreferences(preferences);
    }

    // AdminManagementService delegated methods
    public Page<UserDetailDto> getAllUsers(Pageable pageable) {
        return adminManagementService.getAllUsers(pageable);
    }

    public UserDetailDto updateUserById(Long id, UserAdminUpdateDto adminUpdateRequest, String currentUsername) {
        return adminManagementService.updateUserById(id, adminUpdateRequest, currentUsername);
    }

    public void deleteUser(Long id, String currentUsername) {
        adminManagementService.deleteUser(id, currentUsername);
    }

    public void deactivateUser(String username) {
        adminManagementService.deactivateUser(username);
    }

    public void reactivateUser(Long id) {
        adminManagementService.reactivateUser(id);
    }
}

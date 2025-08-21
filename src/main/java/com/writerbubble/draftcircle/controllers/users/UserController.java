package com.writerbubble.draftcircle.controllers.users;

import com.writerbubble.draftcircle.apidata.LoginRequest;
import com.writerbubble.draftcircle.apidata.RegisterSuccess;
import com.writerbubble.draftcircle.dtos.user.LoginResponseDto;
import com.writerbubble.draftcircle.dtos.user.UserAdminUpdateDto;
import com.writerbubble.draftcircle.dtos.user.UserDetailDto;
import com.writerbubble.draftcircle.dtos.user.UserDto;
import com.writerbubble.draftcircle.models.users.User;
import com.writerbubble.draftcircle.services.UserService;
import com.writerbubble.draftcircle.services.jwt.JwtService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v0/users")
public class UserController {
    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public UserController(UserService userService,
                          AuthenticationManager authenticationManager,
                          JwtService jwtService) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @GetMapping
    @PreAuthorize("hasRole('STAFF') or hasRole('ADMIN')")
    public Page<UserDetailDto> getAllUsers(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size) {

        size = Math.min(size, 20);
        Pageable pageable = PageRequest.of(page, size);
        return userService.getAllUsers(pageable);
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public UserDetailDto getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        return userService.getUserByUsername(username);
    }

    @PostMapping("/register")
    @PreAuthorize("isAnonymous()")
    public RegisterSuccess registerUser(@Valid @RequestBody UserDto userRegister) {
        userService.registerUser(userRegister);
        return new RegisterSuccess(200, "New user registered with success");
    }

    @PutMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public UserDetailDto updateCurrentUser(@Valid @RequestBody UserDto updateRequest) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        return userService.updateUserProfile(username, updateRequest);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('STAFF') or hasRole('ADMIN')")
    public UserDetailDto updateUser(
        @PathVariable Long id,
        @Valid @RequestBody UserAdminUpdateDto adminUpdateRequest) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = auth.getName();

        return userService.updateUserById(id, adminUpdateRequest, currentUsername);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteUser(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = auth.getName();

        userService.deleteUser(id, currentUsername);
        return "User deleted successfully";
    }

    @PostMapping("/login")
    @PreAuthorize("isAnonymous()")
    public LoginResponseDto loginUser(@Valid @RequestBody LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                loginRequest.username(),
                loginRequest.password()
            )
        );

        // Set authentication into context (important if downstream logic relies on it)
        SecurityContextHolder.getContext().setAuthentication(authentication);

        String token = jwtService.generateToken(authentication);

        Object principal = authentication.getPrincipal();
        if (!(principal instanceof User)) {
            throw new IllegalStateException("Authenticated principal is not of expected type User");
        }
        User user = (User) principal;

        userService.updateLastSeen(user.getUsername());

        return new LoginResponseDto(
            token,
            "Bearer",
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.getRole().name()
        );
    }

    @PostMapping("/logout")
    @PreAuthorize("isAuthenticated()")
    public String logoutUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        userService.logoutUser(username);
        return "Logged out successfully";
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('STAFF') or hasRole('ADMIN')")
    public UserDetailDto getUserById(@PathVariable Long id) {
        return userService.getUserById(id);
    }

    @PutMapping("/me/deactivate")
    @PreAuthorize("isAuthenticated()")
    public String deactivateAccount() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        userService.deactivateUser(username);
        return "Account deactivated successfully";
    }

    @PutMapping("/{id}/reactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public String reactivateUser(@PathVariable Long id) {
        userService.reactivateUser(id);
        return "User account reactivated successfully";
    }
}

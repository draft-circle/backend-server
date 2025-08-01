package com.writerbubble.draftcircle.users;


import com.writerbubble.draftcircle.dtos.user.UserDto;
import com.writerbubble.draftcircle.models.users.User;
import com.writerbubble.draftcircle.enums.UserRole;
import com.writerbubble.draftcircle.repositories.users.AuthorProfileRepository;
import com.writerbubble.draftcircle.repositories.users.UserPreferencesRepository;
import com.writerbubble.draftcircle.repositories.users.UserRepository;
import com.writerbubble.draftcircle.services.UserService;
import com.writerbubble.draftcircle.validators.MinimumAgeValidator;
import jakarta.transaction.Transactional;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

@Deprecated(forRemoval = true, since = "1.0.0")
@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private AuthorProfileRepository authorProfileRepository;

    @Autowired
    private UserPreferencesRepository userPreferencesRepository;

    private Clock fixedClock;


    @BeforeEach
    void setup() {
        this.fixedClock = Clock.fixed(
            LocalDate.of(2024, 1, 1)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant(),
            ZoneId.systemDefault()
        );
        MinimumAgeValidator.setClock(fixedClock);
    }



    private UserDto createUserDto(String username, String email, String password, LocalDate dob, UserRole role) {
        UserDto dto = new UserDto();
        dto.setUsername(username);
        dto.setEmail(email);
        dto.setPassword(password);
        dto.setDateOfBirth(dob);
        dto.setRole(role);
        return dto;
    }

    private User registerAndFetchUser(UserDto dto) {
        userService.registerUser(dto);
        return userRepository.findByUsername(dto.getUsername()).orElseThrow();
    }

    @Test
    public void testRegularUser(){
        UserDto dto = new UserDto();
        dto.setUsername("owlrocks_06");
        dto.setEmail("owlrocks.06@example.com");
        dto.setDateOfBirth(LocalDate.of(1993, Month.APRIL, 4));
        dto.setPassword("H5BAcj@NM4u@0x");
        dto.setRole(UserRole.NORMAL); // or null if default applies

        userService.registerUser(dto);

        User savedUser = userRepository.findAll().get(0);
        String token = savedUser.getEmailVerificationToken();

        // Before activation
        assertThat(savedUser.isActive()).isFalse();
        assertThat(savedUser.isEmailVerified()).isFalse();

        // Activate
        userService.activateUser(token);
        savedUser = userRepository.findById(savedUser.getId()).orElseThrow();

        // After activation
        assertThat(savedUser.isActive()).isTrue();
        assertThat(savedUser.isEmailVerified()).isTrue();
        assertThat(savedUser.getUsername()).isEqualTo("owlrocks_06");
        assertThat(savedUser.getPassword()).startsWith("$2");
        assertThat(savedUser.getAuthorProfile()).isNotNull();
        assertThat(savedUser.getUserPreferences()).isNotNull();
    }


    @Test
    void testAdminUser() {
        UserDto dto = createUserDto(
            "owlrocks_06_admin",
            "owlrocks.06_admin@example.com",
            "H5BAcj@NM4u@0x",
            LocalDate.of(1993, Month.APRIL, 4),
            UserRole.ADMIN
        );

        User savedUser = registerAndFetchUser(dto);

        assertThat(userRepository.count()).isEqualTo(1);
        assertThat(savedUser.getUsername()).isEqualTo("owlrocks_06_admin");
        assertThat(savedUser.getEmail()).isEqualTo("owlrocks.06_admin@example.com");
        assertThat(savedUser.getDateOfBirth()).isEqualTo(LocalDate.of(1993, Month.APRIL, 4));
        assertThat(savedUser.getRole()).isEqualTo(UserRole.ADMIN);
    }

    @Test
    void testDuplicateEmailThrowsException() {
        UserDto user1 = createUserDto("user1", "duplicate@example.com", "H5BAcj@NM4u@0x", LocalDate.of(1990, Month.JANUARY, 1), UserRole.NORMAL);
        UserDto user2 = createUserDto("user2", "duplicate@example.com", "wi)9%xnZfW$hWf", LocalDate.of(1992, Month.MARCH, 3), UserRole.NORMAL);

        userService.registerUser(user1);

        assertThatThrownBy(() -> userService.registerUser(user2))
            .isInstanceOf(Exception.class); // Adjust to the expected exception
    }

    @Test
    void testFindByUsername() {
        UserDto dto = createUserDto("findme", "findme@example.com", "wi)9%xnZfW$hWf", LocalDate.of(1989, Month.JULY, 23), UserRole.NORMAL);

        userService.registerUser(dto);

        User foundUser = userRepository.findByUsername("findme").orElse(null);

        assertThat(foundUser).isNotNull();
        assertThat(foundUser.getEmail()).isEqualTo("findme@example.com");
    }

    @Test
    void testUnderageUserValidation() {
        assertThat(fixedClock).as("fixedClock must be initialized").isNotNull();
        LocalDate tooYoung = LocalDate.now(fixedClock).minusYears(5);
        UserDto dto = createUserDto("baby_user", "baby@example.com", "wi)9%xnZfW$hWf",
            tooYoung, UserRole.NORMAL);

        assertThatThrownBy(() -> userService.registerUser(dto))
            .isInstanceOf(Exception.class); // Adjust to ConstraintViolationException if needed
    }

    @Test
    void testCreatedAndUpdatedTimestamps() {
        UserDto dto = createUserDto("timestamped_user", "timestamped@example.com", "wi)9%xnZfW$hWf", LocalDate.of(1990, Month.JANUARY, 1), UserRole.NORMAL);

        User savedUser = registerAndFetchUser(dto);

        assertThat(savedUser.getCreatedAt()).isNotNull();
        assertThat(savedUser.getUpdatedAt()).isNotNull();
        assertThat(savedUser.getCreatedAt()).isEqualTo(savedUser.getUpdatedAt());
    }

    @Test
    void testPasswordIsHashed() {
        String plainPassword = "wi)9%xnZfW$hWf";
        UserDto dto = createUserDto("secure_user", "secure@example.com", plainPassword, LocalDate.of(1990, Month.MARCH, 20), UserRole.NORMAL);

        User savedUser = registerAndFetchUser(dto);

        assertThat(savedUser.getPassword()).isNotEqualTo(plainPassword);
        assertThat(savedUser.getPassword()).startsWith("$2"); // BCrypt
    }

    @Test
    void testDefaultUserRole() {
        UserDto dto = createUserDto("default_role_user", "default@example.com", "wi)9%xnZfW$hWf", LocalDate.of(1995, Month.MAY, 5), null);

        assertThatThrownBy(() -> userService.registerUser(dto))
            .isInstanceOf(ConstraintViolationException.class)
            .hasMessageContaining("Role is required");
    }

    @Test
    public void testUserActivationCreatesProfileAndPreferences() {
        UserDto dto = new UserDto();
        dto.setUsername("to_activate");
        dto.setEmail("to_activate@example.com");
        dto.setPassword("H5BAcj@NM4u@0x");
        dto.setDateOfBirth(LocalDate.of(1990, Month.JUNE, 1));

        userService.registerUser(dto);

        User user = userRepository.findAll().get(0);
        assertThat(user.isActive()).isFalse();
        assertThat(user.getAuthorProfile()).isNull();
        assertThat(user.getUserPreferences()).isNull();

        userService.activateUser(user.getEmailVerificationToken());
        User activated = userRepository.findById(user.getId()).orElseThrow();

        assertThat(activated.isActive()).isTrue();
        assertThat(activated.getAuthorProfile()).isNotNull();
        assertThat(activated.getUserPreferences()).isNotNull();
    }


}

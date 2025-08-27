package com.writerbubble.draftcircle.users;

import com.writerbubble.draftcircle.dtos.user.UserDetailDto;
import com.writerbubble.draftcircle.dtos.user.UserDto;
import com.writerbubble.draftcircle.exceptions.DuplicateResourceException;
import com.writerbubble.draftcircle.exceptions.users.UserTooYoungException;
import com.writerbubble.draftcircle.models.users.User;
import com.writerbubble.draftcircle.repositories.users.UserRepository;
import com.writerbubble.draftcircle.services.users.UserServiceImpl;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.Clock;
import java.time.LocalDate;
import java.time.Month;
import java.time.ZoneId;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

/**
 * <p>This class tests various cases of user creation.</p>
 *
 * <p>Mostly tested for registration and profile validation.</p>
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class UserCreationTest {
    @MockitoBean
    private Clock clock;

    @Autowired
    private UserServiceImpl userServiceImpl;

    @Autowired
    private UserRepository userRepository;

    /**
     * <p>Given a valid profile, create a user and make sure it's active at the end.</p>
     */
    @Test
    public void createUserTest() {
        LocalDate fixedDate = LocalDate.of(2024, 1, 1);
        when(clock.instant()).thenReturn(fixedDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        when(clock.getZone()).thenReturn(ZoneId.systemDefault());

        // Entering user details
        UserDto userCreate = new UserDto();
        userCreate.setUsername("brand_new_owl_06"); // Username is correct
        userCreate.setEmail("brand.new.owl06@example.com"); // email is a valid email
        // User is exactly 20yo
        userCreate.setDateOfBirth(LocalDate.of(2004, Month.JANUARY, 1));
        // Password must be conformed to the rules (14 minimum, A-Za-z0-9 and special characters)
        userCreate.setPassword("H5BAcj@NM4u@0x");

        // Creating the user with our service method
        UserDetailDto userDetails = userServiceImpl.registerUser(userCreate);

        // Assert stuff
        assertThat(userDetails.getUsername()).isEqualTo("brand_new_owl_06");
        assertThat(userDetails.getEmail()).isEqualTo("brand.new.owl06@example.com");

        // Then fetch the user in the database
        User userDb = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();
        assertThat(userDb.getId()).isEqualTo(1L);
        assertThat(userDb.isActive()).isFalse();

        userServiceImpl.activateUser(userDb.getEmailVerificationToken());
        assertThat(userRepository.findById(userDb.getId()).orElseThrow().isActive()).isTrue();

        // Let's make sure our user has the right to see explicit tags
        assertThat(userDb.isMinor(clock)).isFalse();
        userDb.getUserPreferences().setAllowExplicit(true);
        assertThat(userDb.getUserPreferences().isAllowExplicit()).isTrue();

    }

    /**
     * <p>Attempt to register a user under the age of 13, which must fail validation.</p>
     */
    @Test
    public void underageUserCreationTest() {
        LocalDate fixedDate = LocalDate.of(2024, 1, 1);
        when(clock.instant()).thenReturn(fixedDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        when(clock.getZone()).thenReturn(ZoneId.systemDefault());

        // Entering details for an underage user
        UserDto userCreate = new UserDto();
        userCreate.setUsername("young_owl_08"); // Username is correct
        userCreate.setEmail("young.owl08@example.com"); // Email is valid
        // User is 12yo (below the minimum age of 13)
        userCreate.setDateOfBirth(LocalDate.of(2012, Month.FEBRUARY, 1));
        userCreate.setPassword("ValidPassword@123");

        // Assert that the registration process throws a validation exception
        assertThrows(
                UserTooYoungException.class,
                () -> userServiceImpl.registerUser(userCreate)
        );
    }


    /**
     * <p>Attempt to register a user with an invalid password, which must fail validation.</p>
     */
    @Test
    public void invalidPasswordCreationTest() {
        LocalDate fixedDate = LocalDate.of(2024, 1, 1);
        when(clock.instant()).thenReturn(fixedDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        when(clock.getZone()).thenReturn(ZoneId.systemDefault());

        // Entering details for a user with an invalid password
        UserDto userCreate = new UserDto();
        userCreate.setUsername("invalid_password_user"); // Valid username
        userCreate.setEmail("invalid.password.user@example.com"); // Valid email
        userCreate.setDateOfBirth(LocalDate.of(2000, Month.FEBRUARY, 15)); // Valid age
        // Invalid password (does not meet complexity or length requirements)
        userCreate.setPassword("12345");

        // Assert that the registration process throws a validation exception
        assertThrows(
                jakarta.validation.ConstraintViolationException.class,
                () -> userServiceImpl.registerUser(userCreate)
        );
    }

    /**
     * <p>Test registration of a user who just turned 13 years old (minimum age requirement).</p>
     */
    @Test
    public void exactlyThirteenUserTest() {
        LocalDate fixedDate = LocalDate.of(2024, 1, 1);
        when(clock.instant()).thenReturn(fixedDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        when(clock.getZone()).thenReturn(ZoneId.systemDefault());

        // Create user who just turned 13
        UserDto userCreate = new UserDto();
        userCreate.setUsername("elijah_sama");
        userCreate.setEmail("elijah.sama@example.com");
        // Setting birth date to exactly 13 years before the fixed date
        userCreate.setDateOfBirth(LocalDate.of(2011, 1, 1));
        userCreate.setPassword("Secure@Password123");

        // Attempt to register the user
        UserDetailDto userDetails = userServiceImpl.registerUser(userCreate);

        // Verify registration was successful
        assertThat(userDetails.getUsername()).isEqualTo("elijah_sama");
        assertThat(userDetails.getEmail()).isEqualTo("elijah.sama@example.com");

        // Verify user exists in database
        User userDb = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();
        assertThat(userDb.isActive()).isFalse();

        // Activate user and verify activation
        userServiceImpl.activateUser(userDb.getEmailVerificationToken());
        assertThat(userRepository.findById(userDb.getId()).orElseThrow().isActive()).isTrue();
    }

    /**
     * <p>Attempt to register a user with an invalid email, which should fail validation.</p>
     */
    @Test
    public void invalidEmailCreationTest() {
        LocalDate fixedDate = LocalDate.of(2024, 1, 1);
        when(clock.instant()).thenReturn(fixedDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        when(clock.getZone()).thenReturn(ZoneId.systemDefault());

        // Entering details for a user with an invalid email
        UserDto userCreate = new UserDto();
        userCreate.setUsername("invalid_email_user"); // Valid username
        userCreate.setEmail("invalid-email@"); // Invalid email format
        userCreate.setDateOfBirth(LocalDate.of(2000, Month.FEBRUARY, 15)); // Valid age
        userCreate.setPassword("Valid@Password123");

        // Assert that the registration process throws a validation exception
        assertThrows(
                jakarta.validation.ConstraintViolationException.class,
                () -> userServiceImpl.registerUser(userCreate)
        );
    }

    /**
     * <p>Attempts multiple times to register a user with an invalid username, which should fail validation.</p>
     */
    @Test
    public void invalidUsernameCreationTest() {
        LocalDate fixedDate = LocalDate.of(2024, 1, 1);
        when(clock.instant()).thenReturn(fixedDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        when(clock.getZone()).thenReturn(ZoneId.systemDefault());

        // Entering details for a user with an invalid email
        UserDto userCreate = new UserDto();
        userCreate.setUsername("to_change"); // the value we'll change in the test
        userCreate.setEmail("theinvaliduser@example.com");
        userCreate.setDateOfBirth(LocalDate.of(2000, Month.FEBRUARY, 15));
        userCreate.setPassword("Valid@Password123");


        List<String> usernameTooShort = List.of("", "abc", "a1");

        for (String username : usernameTooShort) {
            userCreate.setUsername(username);
            assertThrows(
                jakarta.validation.ConstraintViolationException.class,
                () -> userServiceImpl.registerUser(userCreate)
            );
        }

        List<String> usernameTooLong = List.of("a123456789012345678901234567890123456789012345678901",
            "very_very_long_username_that_is_way_too_pompous_to_be_accepted_by_the_system_save_it_for_the_desc"
            );

        for (String username : usernameTooLong) {
            userCreate.setUsername(username);
            assertThrows(
                jakarta.validation.ConstraintViolationException.class,
                () -> userServiceImpl.registerUser(userCreate)
            );
        }

        List<String> forbiddenCharacters = List.of("user@name", "user.name", "user name", "user#123", "user$money",
            "user!", "user+plus", "user(test)", "user%percent", "user&and", "user*star", "user=equal", "user[test]",
            "user{test}", "user|pipe", "user\\slash", "user:colon", "user;semi", "user\"quote", "user'apostrophe",
            "user<less", "user>greater", "user,comma", "user?question", "user/slash", "user~tilde", "user`backtick",
            "cafféè_writer", "用户名", "пользователь","\uD83E\uDD89_user");

        for (String username : forbiddenCharacters) {
            userCreate.setUsername(username);
            assertThrows(
                jakarta.validation.ConstraintViolationException.class,
                () -> userServiceImpl.registerUser(userCreate)
            );
        }

        // Do a case for null and blank ("  ") username
        userCreate.setUsername(null);
        assertThrows(
            jakarta.validation.ConstraintViolationException.class,
            () -> userServiceImpl.registerUser(userCreate)
        );

        userCreate.setUsername("  ");
        assertThrows(
            jakarta.validation.ConstraintViolationException.class,
            () -> userServiceImpl.registerUser(userCreate)
        );
    }

    /**
     * <p>Tests edge-case usernames. They're unconventional, but they fit the preset rules.</p>
     */
    @Test
    public void edgeCaseUsernameCreationTest() {
        LocalDate fixedDate = LocalDate.of(2024, 1, 1);
        when(clock.instant()).thenReturn(fixedDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        when(clock.getZone()).thenReturn(ZoneId.systemDefault());

        // Entering details for a user with en edge case username
        UserDto userCreate = new UserDto();
        userCreate.setUsername("to_change"); // the value we'll change in the test
        userCreate.setEmail("edgecaseuser@example.com");
        userCreate.setDateOfBirth(LocalDate.of(2000, Month.FEBRUARY, 15));
        userCreate.setPassword("Valid@Password123");


        List<String> usernameEdgeCases = List.of("abcde", "a1234567890123456789012345678901234567890123456789",
            "user_", "_user", "user-name", "-user", "USER123", "user123", "12345", "a-b_c");


        for (int i = 0; i < usernameEdgeCases.size(); i++) {
            String newUsername = usernameEdgeCases.get(i);
            String newEmail = "currentmail_" + i + "@example.com";

            userCreate.setUsername(newUsername);
            userCreate.setEmail(newEmail);
            // should not return any exception
            UserDetailDto userDetails = userServiceImpl.registerUser(userCreate);

            // Verify registration was successful
            assertThat(userDetails.getUsername()).isEqualTo(newUsername);
            assertThat(userDetails.getEmail()).isEqualTo("currentmail_%d@example.com".formatted(i));
        }
    }

    /**
     * <p>Attempt to register a user with an email that is already registered, which should fail.</p>
     */
    @Test
    public void duplicateEmailCreationTest() {
        LocalDate fixedDate = LocalDate.of(2024, 1, 1);
        when(clock.instant()).thenReturn(fixedDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        when(clock.getZone()).thenReturn(ZoneId.systemDefault());

        // Create first user
        UserDto firstUser = new UserDto();
        firstUser.setUsername("first_user");
        firstUser.setEmail("duplicate@example.com");
        firstUser.setDateOfBirth(LocalDate.of(2000, Month.JANUARY, 1));
        firstUser.setPassword("Valid@Password123");

        // Register first user successfully
        UserDetailDto firstUserDetails = userServiceImpl.registerUser(firstUser);
        assertThat(firstUserDetails.getUsername()).isEqualTo("first_user");

        // Create second user with same email
        UserDto secondUser = new UserDto();
        secondUser.setUsername("second_user");
        secondUser.setEmail("duplicate@example.com");
        secondUser.setDateOfBirth(LocalDate.of(2000, Month.JANUARY, 1));
        secondUser.setPassword("Valid@Password123");

        // Assert that registering second user throws exception
        assertThrows(
            DuplicateResourceException.class,
            () -> userServiceImpl.registerUser(secondUser)
        );
    }

    /**
     * <p>Attempt to register a user with an username that is already registered, which should fail.</p>
     */
    @Test
    public void duplicateUsernameCreationTest() {
        LocalDate fixedDate = LocalDate.of(2024, 1, 1);
        when(clock.instant()).thenReturn(fixedDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        when(clock.getZone()).thenReturn(ZoneId.systemDefault());

        // Create first user
        UserDto firstUser = new UserDto();
        firstUser.setUsername("best_writer");
        firstUser.setEmail("notbestwriter@example.com");
        firstUser.setDateOfBirth(LocalDate.of(2000, Month.JANUARY, 1));
        firstUser.setPassword("Valid@Password123");

        // Make sure best_writer was successfully registered successfully
        UserDetailDto firstUserDetails = userServiceImpl.registerUser(firstUser);
        assertThat(firstUserDetails.getUsername()).isEqualTo("best_writer");

        // Create second user with same email
        UserDto secondUser = new UserDto();
        secondUser.setUsername("best_writer");
        secondUser.setEmail("yesbestwriter@example.com");
        secondUser.setDateOfBirth(LocalDate.of(2000, Month.JANUARY, 1));
        secondUser.setPassword("Valid@Password123");

        // Assert that registering second user throws exception
        assertThrows(
            DuplicateResourceException.class,
            () -> userServiceImpl.registerUser(secondUser)
        );
    }
}

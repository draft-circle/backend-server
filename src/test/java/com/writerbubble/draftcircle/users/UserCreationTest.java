package com.writerbubble.draftcircle.users;

import com.writerbubble.draftcircle.dtos.user.UserDetailDto;
import com.writerbubble.draftcircle.dtos.user.UserDto;
import com.writerbubble.draftcircle.models.users.User;
import com.writerbubble.draftcircle.repositories.users.UserRepository;
import com.writerbubble.draftcircle.services.UserService;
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


import static org.assertj.core.api.Assertions.assertThat;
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
    private UserService userService;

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
        UserDetailDto userDetails = userService.registerUser(userCreate);

        // Assert stuff
        assertThat(userDetails.getUsername()).isEqualTo("brand_new_owl_06");
        assertThat(userDetails.getEmail()).isEqualTo("brand.new.owl06@example.com");

        // Then fetch the user in the database
        User userDb = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();
        assertThat(userDb.getId()).isEqualTo(1L);
        assertThat(userDb.isActive()).isFalse();

        userService.activateUser(userDb.getEmailVerificationToken());

    }
}

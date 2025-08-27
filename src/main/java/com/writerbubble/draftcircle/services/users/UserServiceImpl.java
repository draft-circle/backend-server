package com.writerbubble.draftcircle.services.users;

import com.writerbubble.draftcircle.config.keycloak.KeycloakPropertiesConfig;
import com.writerbubble.draftcircle.dtos.auth.UserRegisterDto;
import com.writerbubble.draftcircle.dtos.user.UserShowDto;
import com.writerbubble.draftcircle.dtos.user.UserUpdateDto;
import com.writerbubble.draftcircle.exceptions.DuplicateResourceException;
import com.writerbubble.draftcircle.exceptions.ResourceNotFoundException;
import com.writerbubble.draftcircle.exceptions.users.UserTooYoungException;
import com.writerbubble.draftcircle.models.users.User;
import com.writerbubble.draftcircle.repositories.users.UserRepository;
import com.writerbubble.draftcircle.services.keycloak.KeycloakAdminServiceImpl;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.Period;
import java.util.UUID;

@Service
@Slf4j
public class UserServiceImpl implements UserService {
    private final Clock clock;
    private final UserRepository userRepository;
    private final Keycloak keycloak;
    private final KeycloakPropertiesConfig propertiesConfig;
    private final KeycloakAdminServiceImpl keycloakAdminService;

    public UserServiceImpl(Clock clock,
                           UserRepository userRepository,
                           Keycloak keycloak,
                           KeycloakPropertiesConfig propertiesConfig,
                           KeycloakAdminServiceImpl keycloakAdminService
    ) {
        this.clock = clock;
        this.userRepository = userRepository;
        this.keycloak = keycloak;
        this.propertiesConfig = propertiesConfig;
        this.keycloakAdminService = keycloakAdminService;
    }

    /**
     * Lakes sure the age of the user is compliant with the minimum age requirement.
     * @param dateOfBirth the date of birth of the user
     */
    private void validateUserAge(LocalDate dateOfBirth) {
        if (dateOfBirth == null) {
            throw new IllegalArgumentException("Date of birth is required");
        }

        int age = Period.between(dateOfBirth, LocalDate.now(clock)).getYears();
        if (age < 13) {
            throw new UserTooYoungException(age);
        }
    }


    @Override
    public UserShowDto create(@Valid UserRegisterDto dto) throws DuplicateResourceException {
        if (existsByEmail(dto.email())) {
            throw new DuplicateResourceException("email", dto.email());
        }
        if (existsByUsername(dto.username())) {
            throw new DuplicateResourceException("username", dto.username());
        }
        validateUserAge(dto.dateOfBirth());

        // 1. Create user in Keycloak
        UserRepresentation kcUser = new UserRepresentation();
        kcUser.setUsername(dto.username());
        kcUser.setEmail(dto.email());
        kcUser.setEnabled(false);

        String keycloakId = keycloakAdminService.createUser(kcUser, dto.password());

        // 2. Create user locally
        User user = new User(dto.email(), dto.username(), dto.dateOfBirth(), dto.role());
        user.setKeycloakId(keycloakId);

        String token = UUID.randomUUID().toString();
        user.setEmailVerificationToken(token);
        user.setActive(false);
        user.setEmailVerified(false);

        userRepository.save(user);

        return new UserShowDto(
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.getDateOfBirth(),
            user.getRole()
        );
    }

    @Override
    public UserShowDto findById(Long id) throws ResourceNotFoundException {
        User user =  userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("user", id));

        return new UserShowDto(
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.getDateOfBirth(),
            user.getRole()
        );
    }

    @Override
    public UserShowDto findByUsername(String username) throws ResourceNotFoundException {
       User user =  userRepository.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("user", username));

       return new UserShowDto(
           user.getId(),
           user.getUsername(),
           user.getEmail(),
           user.getDateOfBirth(),
           user.getRole()
       );
    }

    @Override
    public UserShowDto findByEmail(String email) throws ResourceNotFoundException {
        User user =  userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("user", email));

        return new UserShowDto(
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.getDateOfBirth(),
            user.getRole()
        );
    }

    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    @Override
    public UserShowDto update(Long id, UserUpdateDto dto) throws ResourceNotFoundException {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("user", id));

        UserRepresentation rep = new UserRepresentation();
        boolean needsUpdate = false;

        if (dto.password() != null && !dto.password().isBlank()) {
            keycloakAdminService.updatePassword(user.getKeycloakId(), dto.password());
        }
        if (dto.email() != null && !dto.email().isBlank()) {
            user.setEmail(dto.email());
            rep.setEmail(dto.email());
            needsUpdate = true;
        }
        if (dto.username() != null && !dto.username().isBlank()) {
            user.setUsername(dto.username());
            rep.setUsername(dto.username());
            needsUpdate = true;
        }
        if (dto.dateOfBirth() != null) {
            user.setDateOfBirth(dto.dateOfBirth());
        }
        if (dto.role() != null) {
            user.setRole(dto.role());
        }

        if (needsUpdate) {
            keycloakAdminService.updateUser(user.getKeycloakId(), rep);
        }

        userRepository.save(user);

        return new UserShowDto(
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.getDateOfBirth(),
            user.getRole()
        );
    }

    @Override
    public void delete(Long id) throws ResourceNotFoundException {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("user", id));

        keycloakAdminService.deleteUserFromRealm(user.getKeycloakId());
        userRepository.delete(user);
    }

    @Override
    public Page<UserShowDto> findAll(Pageable pageable) {
        return null;
    }
}

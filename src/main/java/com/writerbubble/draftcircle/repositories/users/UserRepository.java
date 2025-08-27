package com.writerbubble.draftcircle.repositories.users;

import com.writerbubble.draftcircle.models.users.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;


public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    Optional<User> findByEmailVerificationToken(String token);

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);

    Optional<User> findByKeycloakId(String keycloakId);
}

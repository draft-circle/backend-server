package com.writerbubble.draftcircle.repositories.users;

import com.writerbubble.draftcircle.models.users.AuthorProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthorProfileRepository extends JpaRepository<AuthorProfile, Long> {
}

package com.writerbubble.draftcircle.repositories.users;

import com.writerbubble.draftcircle.models.users.UserPreferences;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserPreferencesRepository extends JpaRepository<UserPreferences, Long> {
}

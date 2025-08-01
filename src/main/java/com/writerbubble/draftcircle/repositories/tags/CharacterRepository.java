package com.writerbubble.draftcircle.repositories.tags;

import com.writerbubble.draftcircle.models.tags.Character;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CharacterRepository extends JpaRepository<Character, Long> {
}

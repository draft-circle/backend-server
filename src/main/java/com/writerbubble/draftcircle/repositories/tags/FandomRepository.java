package com.writerbubble.draftcircle.repositories.tags;

import com.writerbubble.draftcircle.models.tags.Fandom;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FandomRepository extends JpaRepository<Fandom, Long> {
    Optional<Fandom> findByName(String name);
    boolean existsByName(String name);
}

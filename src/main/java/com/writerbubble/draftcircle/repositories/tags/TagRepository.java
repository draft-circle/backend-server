package com.writerbubble.draftcircle.repositories.tags;

import com.writerbubble.draftcircle.models.tags.Tag;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TagRepository extends JpaRepository<Tag, Long> {
}

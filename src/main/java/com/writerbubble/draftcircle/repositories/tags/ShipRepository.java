package com.writerbubble.draftcircle.repositories.tags;

import com.writerbubble.draftcircle.models.tags.Ship;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShipRepository extends JpaRepository<Ship, Long> {
}

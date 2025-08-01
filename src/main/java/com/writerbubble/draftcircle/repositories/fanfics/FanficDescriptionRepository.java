package com.writerbubble.draftcircle.repositories.fanfics;

import com.writerbubble.draftcircle.models.fanfics.FanficDescription;
import com.writerbubble.draftcircle.models.users.AuthorProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


public interface FanficDescriptionRepository extends JpaRepository<FanficDescription, Long> {
    List<FanficDescription> findByAuthor(AuthorProfile author);
}

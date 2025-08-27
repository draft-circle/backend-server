package com.writerbubble.draftcircle.tags;

import com.writerbubble.draftcircle.config.AppConfig;
import com.writerbubble.draftcircle.enums.FandomCategories;
import com.writerbubble.draftcircle.models.tags.Fandom;
import com.writerbubble.draftcircle.repositories.tags.FandomRepository;
import com.writerbubble.draftcircle.services.users.UserServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import({AppConfig.class, UserServiceImpl.class})
@EntityScan("com.writerbubble.draftcircle.models")
@ActiveProfiles("test")
public class FandomRepositoryTest {

    @Autowired
    private FandomRepository fandomRepository;

    @Test
    void testSaveAndRetrieveFandom() {
        TreeSet<FandomCategories> categories = new TreeSet<>();
        categories.add(FandomCategories.VIDEO_GAMES);
        categories.add(FandomCategories.MOVIES);

        Fandom fandom = new Fandom("Zelda Universe", "A classic Nintendo franchise", categories);
        Fandom saved = fandomRepository.save(fandom);

        Optional<Fandom> retrieved = fandomRepository.findById(saved.getId());
        assertTrue(retrieved.isPresent());
        assertEquals("Zelda Universe", retrieved.get().getName());
        assertEquals(2, retrieved.get().getCategories().size());
    }

    @Test
    void testUniqueNameConstraint() {
        Fandom fandom1 = new Fandom("Final Fantasy", "RPG game", new TreeSet<>(Set.of(FandomCategories.VIDEO_GAMES)));
        Fandom fandom2 = new Fandom("Final Fantasy", "Duplicate entry", new TreeSet<>(Set.of(FandomCategories.ANIME_MANGA)));

        fandomRepository.save(fandom1);
        assertThrows(Exception.class, () -> {
            fandomRepository.saveAndFlush(fandom2);
        });
    }

    @Test
    void testCategoryPersistence() {
        TreeSet<FandomCategories> categories = new TreeSet<>();
        categories.add(FandomCategories.ANIME_MANGA);
        categories.add(FandomCategories.LITERATURE);

        Fandom fandom = new Fandom("Attack on Titan", "Dark fantasy anime", categories);
        fandomRepository.save(fandom);

        Optional<Fandom> result = fandomRepository.findById(fandom.getId());
        assertTrue(result.isPresent());
        assertTrue(result.get().getCategories().contains(FandomCategories.LITERATURE));
        assertTrue(result.get().getCategories().contains(FandomCategories.ANIME_MANGA));
    }

    @Test
    void testBlankNameFailsValidation() {
        Fandom fandom = new Fandom("", "Empty name", new TreeSet<>(Set.of(FandomCategories.MOVIES)));

        assertThrows(Exception.class, () -> {
            fandomRepository.saveAndFlush(fandom);
        });
    }

    @Test
    void testToStringDoesNotThrow() {
        Fandom fandom = new Fandom("Star Wars", "Galactic saga", new TreeSet<>(Set.of(FandomCategories.MOVIES)));
        assertDoesNotThrow(fandom::toString);
    }

    @Test
    void testFindByName() {
        Fandom fandom = new Fandom("Naruto", "Ninja anime", new TreeSet<>(Set.of(FandomCategories.ANIME_MANGA)));
        fandomRepository.save(fandom);

        Optional<Fandom> found = fandomRepository.findByName("Naruto");
        assertTrue(found.isPresent());
    }

}

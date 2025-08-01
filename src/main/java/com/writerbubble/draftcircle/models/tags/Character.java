package com.writerbubble.draftcircle.models.tags;

import com.writerbubble.draftcircle.converters.CharacterGenderConverter;
import com.writerbubble.draftcircle.enums.CharacterGender;
import com.writerbubble.draftcircle.models.base.OwnedBaseEntity;
import jakarta.persistence.*;

/**
 * <p>Character model</p>
 *
 * <p>A character can belong to a fandom or be an original character. A character's gender is determinant in
 * flagging the ship's category. The character's importance determines if it's a cameo, a reoccurring
 * character or a major one.</p>
 */
@Entity
@Table(name = "characters", indexes = {@Index(name = "idx_character_name", columnList = "name", unique = true)})
public class Character extends OwnedBaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * <p>Full name of the character</p>
     */
    @Column(name = "name", nullable = false, length = 255, unique = true)
    private String name;

    /**
     * <p>Gender of the character.</p>
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "gender", nullable = false)
    @Convert(converter = CharacterGenderConverter.class)
    private CharacterGender gender;

    @Column(name = "is_original", nullable = false)
    private boolean isOriginal;

    // Many-to-one relationship with Fandom
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fandom_id")
    private Fandom fandom;

    public Character() {
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public CharacterGender getGender() {
        return gender;
    }

    public void setGender(CharacterGender gender) {
        this.gender = gender;
    }

    public boolean isOriginal() {
        return isOriginal;
    }

    public void setOriginal(boolean original) {
        isOriginal = original;
    }

    public Fandom getFandom() {
        return fandom;
    }

    public void setFandom(Fandom fandom) {
        this.fandom = fandom;
    }
}

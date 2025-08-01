package com.writerbubble.draftcircle.models.compkeys;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class CharacterImportanceKey implements Serializable {

    @Column(name = "fanfic_id")
    Long fanficId;

    @Column(name = "character_id")
    Long characterId;

    // standard constructors, getters, and setters
    // hashcode and equals implementation

    public CharacterImportanceKey() {
    }

    public Long getFanficId() {
        return fanficId;
    }

    public void setFanficId(Long fanficId) {
        this.fanficId = fanficId;
    }

    public Long getCharacterId() {
        return characterId;
    }

    public void setCharacterId(Long characterId) {
        this.characterId = characterId;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof CharacterImportanceKey that)) return false;
        return Objects.equals(fanficId, that.fanficId) && Objects.equals(characterId, that.characterId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(fanficId, characterId);
    }
}

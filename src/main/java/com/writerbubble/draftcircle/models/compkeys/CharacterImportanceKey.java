package com.writerbubble.draftcircle.models.compkeys;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.Objects;

@Setter
@Getter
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

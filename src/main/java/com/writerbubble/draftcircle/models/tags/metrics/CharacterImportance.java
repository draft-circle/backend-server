package com.writerbubble.draftcircle.models.tags.metrics;

import com.writerbubble.draftcircle.models.fanfics.FanficChapter;
import com.writerbubble.draftcircle.models.tags.Character;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

@Setter
@Getter
@Entity
@Table(name = "character_importance", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"fanfic_ch_id", "character_id"})
})
public class CharacterImportance extends Importance{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "fanfic_ch_id")
    private FanficChapter fanficChapter;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "character_id", nullable = false)
    private Character character;

    public CharacterImportance() {
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        CharacterImportance that = (CharacterImportance) o;

        return fanficChapter.equals(that.fanficChapter) &&
            character.equals(that.character);
    }

    @Override
    public int hashCode() {
        return Objects.hash(fanficChapter, character);
    }
}

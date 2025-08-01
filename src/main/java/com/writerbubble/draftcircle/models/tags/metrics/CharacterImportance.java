package com.writerbubble.draftcircle.models.tags.metrics;

import com.writerbubble.draftcircle.models.fanfics.FanficChapter;
import com.writerbubble.draftcircle.models.tags.Character;
import jakarta.persistence.*;

import java.util.Objects;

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

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public FanficChapter getFanficChapter() {
        return fanficChapter;
    }

    public void setFanficChapter(FanficChapter fanficChapter) {
        this.fanficChapter = fanficChapter;
    }

    public Character getCharacter() {
        return character;
    }

    public void setCharacter(Character character) {
        this.character = character;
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

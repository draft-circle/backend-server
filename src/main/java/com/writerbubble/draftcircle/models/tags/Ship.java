package com.writerbubble.draftcircle.models.tags;

import com.writerbubble.draftcircle.converters.CharacterRelationTypeConverter;
import com.writerbubble.draftcircle.enums.CharacterRelationType;
import com.writerbubble.draftcircle.models.base.OwnedBaseEntity;
import jakarta.persistence.*;

/**
 * <p>The ship model</p>
 *
 * <p>A ship is a relationship between two characters. These characters can belong to the same fandom or not.
 * Not being in the same fandom will result in a crossover ship.</p>
 *
 * <p>The ship can be platonic or romantic.</p>
 *
 * <p>The ship's importance determines if it's a major ship, a minor one or a background one.
 * The top/bottom dynamics are mostly used for m/m ships, although any ship can use it, even
 * if it's not advised as per the fandom's convention codes.</p>
 *
 */
@Entity
@Table(name = "ships")
public class Ship extends OwnedBaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * <p>The relationship type of the ship. Can be either platonic or romantic.</p>
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "relation_type", nullable = false)
    @Convert(converter = CharacterRelationTypeConverter.class)
    private CharacterRelationType relationType;

    /**
     * <p>The first character of the ship. Located leftwards in representation.</p>
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "first_character_id", nullable = false)
    private Character firstCharacter;

    /**
     * <p>The second character of the ship. Located rightwards in representation.</p>
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "second_character_id", nullable = false)
    private Character secondCharacter;

    /**
     * <p>Whether the top/bottom dynamics are enabled or not.</p>
     */
    @Column(name = "tb_dynamics_enabled", nullable = false)
    private boolean tbDynamicsEnabled = false;

    public Ship() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public CharacterRelationType getRelationType() {
        return relationType;
    }

    public void setRelationType(CharacterRelationType relationType) {
        this.relationType = relationType;
    }

    public Character getFirstCharacter() {
        return firstCharacter;
    }

    public void setFirstCharacter(Character firstCharacter) {
        this.firstCharacter = firstCharacter;
    }

    public Character getSecondCharacter() {
        return secondCharacter;
    }

    public void setSecondCharacter(Character secondCharacter) {
        this.secondCharacter = secondCharacter;
    }

    public boolean isTbDynamicsEnabled() {
        return tbDynamicsEnabled;
    }

    public void setTbDynamicsEnabled(boolean tbDynamicsEnabled) {
        this.tbDynamicsEnabled = tbDynamicsEnabled;
    }

    // Computed fields (not persisted)

    /**
     * <p>Evaluates the type of ship based on the character's gender.</p>
     * @return The denomination for the type of ship: ["m/m", "f/f", "het", "other"]
     */
    @Transient
    public String getShipType() {
        if (firstCharacter == null || secondCharacter == null) return "other";

        String g1 = firstCharacter.getGender().getDatabaseValue();
        String g2 = secondCharacter.getGender().getDatabaseValue();

        if ((g1.equals("m") && g2.equals("f")) || (g1.equals("f") && g2.equals("m")))
            return "het";
        if (g1.equals("m") && g2.equals("m")) return "m/m";
        if (g1.equals("f") && g2.equals("f")) return "f/f";

        return "other";
    }

    @Transient
    public boolean hasOriginalCharacter() {
        if (firstCharacter == null || secondCharacter == null) return false;
        return firstCharacter.isOriginal() || secondCharacter.isOriginal();
    }

    @Transient
    public boolean isCrossoverShip() {
        if (firstCharacter == null || secondCharacter == null) return false;
        return !firstCharacter.getFandom().getName().equals(secondCharacter.getFandom().getName());
    }
}

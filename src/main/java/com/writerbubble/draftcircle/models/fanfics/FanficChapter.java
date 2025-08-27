package com.writerbubble.draftcircle.models.fanfics;

import com.writerbubble.draftcircle.models.base.OwnedBaseEntity;
import com.writerbubble.draftcircle.models.tags.Tag;
import com.writerbubble.draftcircle.models.tags.metrics.CharacterImportance;
import com.writerbubble.draftcircle.models.tags.metrics.ShipImportance;
import com.writerbubble.draftcircle.models.tags.metrics.TagFrequency;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

/**
 * <p>A fanfic chapter</p>
 * <p>The main content is here. The "content" field is where the text lies.</p>
 * <p>Each chapter has an author_notes section at the top and bottom of the content.</p>
 * <p>If the chapter exceptionally has explicit content, marks it as such.</p>
 * <p>A chapter with restricted access means you must be logged in to read and comment.</p>
 */
@Setter
@Getter
@Entity
@Table(name = "fanfic_chapters", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"fanfic_description_id", "number"})
})
public class FanficChapter extends OwnedBaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * <p>The fanfic summary this chapter belongs to.</p>
     */
    @ManyToOne
    @JoinColumn(name = "fanfic_description_id", nullable = false)
    private FanficDescription fanficDescription;

    /**
     * <p>The chapter's number.</p>
     */
    @Column(name = "number", nullable = false)
    private int number;

    /**
     * <p>The chapter's title. Required. Must not exceed 300 characters.</p>
     */
    @Size(max = 300, message = "Chapter title must not exceed 300 characters")
    @NotBlank
    @Column(name = "title", nullable = false, length = 300)
    private String title;

    /**
     * <p>The content of the chapter. No limit over the text.</p>
     */
    @Column( name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;


    /**
     * <p>Author's notes at the top of the chapter. Must not exceed 1000 characters. Optional.</p>
     * <p>Can be used as a summary of what's incoming in the chapter, potential triggers, surprises, etc...</p>
     */
    @Size(max = 1000, message = "Author notes (top) must not exceed 1000 characters")
    @Column(name = "author_notes_top", length = 1000)
    private String authorNotesTop;


    /**
     * <p>Author's notes at the bottom of the chapter. Must not exceed 1000 characters. Optional.</p>
     * <p>Can be used as footnotes.</p>
     */
    @Size(max = 1000, message = "Author notes (bottom) must not exceed 1000 characters")
    @Column(name = "author_notes_bottom", length = 1000)
    private String authorNotesBottom;

    /**
     * <p>States of the chapter is explicit (contains mature content) or not.</p>
     */
    @Column(name = "is_explicit", nullable = false)
    private boolean isExplicit;

    /**
     * <p>Defines whether the chapter is restricted or not.</p>
     */
    @Column(name = "is_restricted", nullable = false)
    private boolean isRestricted;

    // Many-to-many relationships defined by the Importance
    /**
     * <p>The characters present in the chapter.</p>
     */
    @OneToMany(mappedBy = "fanficChapter")
    Set<CharacterImportance> characters;

    /**
     * <p>The tags used for the chapter.</p>
     */
    @OneToMany(mappedBy = "fanficChapter")
    Set<TagFrequency> tags;

    /**
     * <p>The ships used for the chapter.</p>
     */
    @OneToMany(mappedBy = "fanficChapter")
    Set<ShipImportance> ships;

    public FanficChapter() {
    }

    // Util methods

    /**
     * <p>Returns the word count of the chapter</p>
     * <p>Uses a simple space split. <i>Might use a better tokenizer to get the count.</i></p>
     * @return A number representing the word count
     */
    @Transient
    public int getWordCount() {
        return content == null ? 0 : content.split("\\s+").length;
    }


}

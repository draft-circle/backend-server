package com.writerbubble.draftcircle.models.fanfics;

import com.writerbubble.draftcircle.converters.LanguageConverter;
import com.writerbubble.draftcircle.enums.FanficAccessLevel;
import com.writerbubble.draftcircle.enums.FanficRating;
import com.writerbubble.draftcircle.enums.FanficStatus;
import com.writerbubble.draftcircle.enums.Language;
import com.writerbubble.draftcircle.models.base.OwnedBaseEntity;
import com.writerbubble.draftcircle.models.tags.Fandom;
import com.writerbubble.draftcircle.models.tags.Tag;
import com.writerbubble.draftcircle.models.tags.metrics.CharacterImportance;
import com.writerbubble.draftcircle.models.tags.metrics.ShipImportance;
import com.writerbubble.draftcircle.models.tags.metrics.TagFrequency;
import com.writerbubble.draftcircle.models.users.AuthorProfile;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * <p>The metadata of a fanfic</p>
 *
 * <p>Each fanfic has an author, but the fanfic can be bookmarked and commented by multiple users.</p>
 *
 * <p>Each fanfic has a title and a short description. The cover image is optional.</p>
 *
 * <p>When a fanfic description is posted, the number of chapters is automatically set to 1. A
 * <code>FanficDescription</code> and <code>FanficChapter</code> are automatically linked.</p>
 *
 * <p>Everytime the fanfic has a new chapter appended, the update timestamp is updated. The behavior comes
 * from <code>BaseEntity</code>.</p>
 *
 * <p>Each fanfic has a view count. The count increases everytime a user walks into
 * any chapter (first, default or latest, for example).</p>
 *
 * <p>The rating is used to determine the content of the fanfic and is based on a fandom popular metric.
 * If the rating is MA (mature, explicit content), the fanfic is immediately restricted to users who
 * are 18+ and have the <code>UserPreferences.allowExplicit</code> option turned on.</p>
 *
 * <p>A fanfic with restricted access means you must be logged in to read and comment.</p>
 */
@Entity
@Table(name = "fanfics", indexes = {
    @Index(name = "idx_fanfic_author", columnList = "author_id"),
    @Index(name = "idx_fanfic_rating", columnList = "rating")
})
public class FanficDescription extends OwnedBaseEntity {
    /**
     * Unique identifier for the fanfic.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * <p>Title of the fanfic. Required. Must not exceed 255.</p>
     *
     * <p>A captivating title for your story!</p>
     */
    @NotBlank
    @Size(max = 255)
    @Column(nullable = false, length = 255)
    private String title;

    /**
     * <p>The description of your story. Required. Doesn't exceed 5000 characters.</p>
     */
    @Column(nullable = false, length = 5000)
    private String description;

    /**
     * <p>A cover image for your story. Optional. Uses the default image.</p>
     */
    @Column(name = "cover_image", length = 255)
    private String coverImageLink = "default.png";

    /**
     * <p>The status of the fanfic.</p>
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private FanficStatus status;

    /**
     * <p>The counter for the number of views. Increases everytime another user goes on the page. Starts at 0.</p>
     *
     * <p><i>Note: I want the view count to increase everytime another user clicks on the fanfic's link. I
     * also want to memorize the timestamp at which the chapter was viewed.</i></p>
     */
    @Column(name = "view_count", nullable = false)
    private int viewCount = 0;

    /**
     * <p>The rating of the fanfic.</p>
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "rating", nullable = false)
    private FanficRating rating;

    /**
     * <p>The language the fanfic is written in.</p>
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "language", nullable = false)
    @Convert(converter = LanguageConverter.class)
    private Language language;

    /**
     * <p>The level of access of the fic.</p>
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "access_level", nullable = false)
    private FanficAccessLevel accessLevel;

    // Many-to-one relationship with AuthorProfile
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private AuthorProfile author;

    // One-to-many relationship with FanficChapter
    @OneToMany(mappedBy = "fanficDescription", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<FanficChapter> chapters = new ArrayList<>();

    // Many-to-many relationship with fandoms
    /**
     * <p>The fandoms the fanfic is flagged under.</p>
     * <p>Several fandoms means the fanfic is a cross-over.</p>
     */
    @ManyToMany
    @JoinTable(
        name = "fanfic_fandoms",
        joinColumns = @JoinColumn(name = "fanfic_id"),
        inverseJoinColumns = @JoinColumn(name = "fandom_id")
    )
    private List<Fandom> fandoms = new ArrayList<>();

    // Constructors
    public FanficDescription() {
    }

    public FanficDescription(String title, String description, String coverImageLink, FanficStatus status,
                             int viewCount, FanficRating rating, Language language, FanficAccessLevel accessLevel,
                             AuthorProfile author, List<FanficChapter> chapters, List<Fandom> fandoms) {
        this.title = title;
        this.description = description;
        this.coverImageLink = coverImageLink;
        this.status = status;
        this.viewCount = viewCount;
        this.rating = rating;
        this.language = language;
        this.accessLevel = accessLevel;
        this.author = author;
        this.chapters = chapters;
        this.fandoms = fandoms;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }


    public AuthorProfile getAuthor() {
        return author;
    }

    public void setAuthor(AuthorProfile author) {
        this.author = author;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCoverImageLink() {
        return coverImageLink;
    }

    public void setCoverImageLink(String coverImageLink) {
        this.coverImageLink = coverImageLink;
    }

    public FanficStatus getStatus() {
        return status;
    }

    public void setStatus(FanficStatus status) {
        this.status = status;
    }

    public int getViewCount() {
        return viewCount;
    }

    public void setViewCount(int viewCount) {
        this.viewCount = viewCount;
    }

    public FanficRating getRating() {
        return rating;
    }

    public void setRating(FanficRating rating) {
        this.rating = rating;
    }

    public Language getLanguage() {
        return language;
    }

    public void setLanguage(Language language) {
        this.language = language;
    }

    public FanficAccessLevel getAccessLevel() {
        return accessLevel;
    }

    public void setAccessLevel(FanficAccessLevel accessLevel) {
        this.accessLevel = accessLevel;
    }

    public List<FanficChapter> getChapters() {
        return chapters;
    }

    public void setChapters(List<FanficChapter> chapters) {
        this.chapters = chapters;
    }

    public List<Fandom> getFandoms() {
        return fandoms;
    }

    public void setFandoms(List<Fandom> fandoms) {
        this.fandoms = fandoms;
    }

    // Util methods

    /**
     * Gets the number of chapters for this fanfic.
     * @return The number of chapters for this fanfic
     */
    @Transient
    public int getChapterCount() {
        return chapters != null ? chapters.size() : 0;
    }

    /**
     * <p>Returns the tags globally used in the fic. If the tag shows multiple times, keep the one with the
     * highest frequency.</p>
     * @return A unique set of tags and their frequencies
     */
    @Transient
    public Set<TagFrequency> getTags() {
        return new HashSet<>(chapters.stream()
            .flatMap(ch -> ch.getTags().stream())
            .collect(Collectors.toMap(
                TagFrequency::getTag,
                tf -> tf,
                (tf1, tf2) -> tf1.getFreqLevel().ordinal() >= tf2.getFreqLevel().ordinal() ? tf1 : tf2 // keep the higher frequency
            ))
            .values());
    }


    /**
     * <p>Gets all ships from all chapters. Highest frequency wins in case of items with same definition.</p>
     * @return  A unique set of ships and their importance in-story.
     */
    @Transient
    public Set<ShipImportance> getShips() {
        return new HashSet<>(chapters.stream()
            .flatMap(ch -> ch.getShips().stream())
            .collect(Collectors.toMap(
                ShipImportance::getShip,
                ship -> ship,
                (ship1, ship2) -> ship1.getLevel().ordinal() >= ship2.getLevel().ordinal() ? ship1 : ship2
            )).values());
    }

    /**
     * Gets all characters from all chapters.
     * @return A unique set of characters and their importance in-story.
     */
    @Transient
    public Set<CharacterImportance> getCharacters() {
        return new HashSet<>(chapters.stream()
            .flatMap(ch -> ch.getCharacters().stream())
            .collect(Collectors.toMap(
                CharacterImportance::getCharacter,
                chara -> chara,
                (chara1, chara2) -> chara1.getLevel().ordinal() >= chara2.getLevel().ordinal() ? chara1: chara2
            ))
            .values());
    }

    /**
     * Specifies if the fic is a crossover or not
     * @return true if the story is a crossover, false otherwise
     */
    @Transient
    public boolean isCrossOver() {
        return fandoms != null && fandoms.size() > 1;
    }


}

package com.writerbubble.draftcircle.models.tags;

import com.writerbubble.draftcircle.converters.FandomCategoriesConverter;
import com.writerbubble.draftcircle.enums.FandomCategories;
import com.writerbubble.draftcircle.models.base.OwnedBaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

/**
 * The name of the fandom
 * <p></p>
 * The fandom must be at least known on the internet.
 * <p></p>
 * When the category is <i>"original"</i>, the fandom is the name of the work or series
 * created by the author. Therefore, it is not affiliated to any known franchise
 * or work.
 *
 * <p><b>Note:</b> only users with a role from STAFF and above can add and delete new
 * fandoms to the database.</p>
 * <p>Regular users can submit their fandom suggestions from the suggestion box.</p>
 * <p>Anybody can see fandoms as well as the detail per ID.</p>
 */
@Entity
@Table(name = "fandoms", indexes = {
        @Index(name = "idx_fandom_name", columnList = "name")
})
public class Fandom extends OwnedBaseEntity {
    /**
     * The ID of the fandom.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * <p>The name of a fandom. It must come from a series with at least 10 followers.</p>
     * <p>Each fandom name is unique.</p>
     */
    @NotBlank
    @Size(max = 255)
    @Column(name = "name", nullable = false, length = 255, unique = true)
    private String name;

    /**
     * A long description of the fandom.
     */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * <p>The categories this fandom belongs to.</p>
     * <p>If this fandom is present in several categories, only keep the most relevant ones.</p>
     * <p><i>(ie. no need to specify Sports when the fandom is mostly present in Books and Cartoons.)</i></p>
     */
    @ElementCollection(targetClass = FandomCategories.class, fetch = FetchType.EAGER)
    @CollectionTable(
        name = "fandom_categories",
        joinColumns = @JoinColumn(name = "fandom_id")
    )
    @Enumerated(EnumType.STRING)
    @Column(name = "categories", nullable = false)
    @Convert(converter = FandomCategoriesConverter.class)
    private Set<FandomCategories> categories = new TreeSet<>();


    @OneToMany(mappedBy = "fandom", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Character> characters = new HashSet<>();

    // Default constructor
    public Fandom() {}

    // Constructor
    public Fandom(String name, String description, TreeSet<FandomCategories> categories) {
        this.name = name;
        this.description = description;
        this.categories = categories;
    }

    // Getters and setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Set<FandomCategories> getCategories() {
        return categories;
    }

    public void setCategories(TreeSet<FandomCategories> categories) {
        this.categories = categories;
    }

    public void setCategories(Set<FandomCategories> categories) {
        this.categories = categories;
    }

    public Set<Character> getCharacters() {
        return characters;
    }

    public void setCharacters(Set<Character> characters) {
        this.characters = characters;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Fandom fandom)) return false;
        return Objects.equals(id, fandom.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Fandom{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", categories=" + categories +
                '}';
    }
}

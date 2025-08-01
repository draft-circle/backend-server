package com.writerbubble.draftcircle.models.tags;


import com.writerbubble.draftcircle.models.base.OwnedBaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Objects;

/**
 * <p>Fanfic tag description</p>
 * <p>A tag is attached to a fic or chapter to describe the content in it.</p>
 * <p>The estimated frequency is used for multipart stories and allows the author to estimate how frequent
 * the use will be (from one chapter only to the entirety of the fic).</p>
 * <p>If the tag is explicit (reserved for mature content), it will be hidden from minors and users
 * turning <code>UserPreferences.allowExplicit</code> off.</p>
 */
@Entity
@Table(name = "tags", indexes = {@Index(name = "idx_tag_name", columnList = "name", unique = true)})
public class Tag extends OwnedBaseEntity {
    /**
     * The ID of the tag.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * <p>The name of the tag. Must be unique</p>
     */
    @Column(unique = true, nullable = false, length = 50)
    @NotBlank
    @Size(max = 50, message = "Tag name must not exceed 50 characters")
    private String name;

    /**
     * <p>The description of the tag. Required.</p>
     */
    @Column(nullable = false, columnDefinition = "TEXT")
    @NotBlank
    private String description;

    /**
     * <p>Whether the tag is explicit or not.</p>
     */
    @Column(nullable = false)
    private boolean isExplicit;

    public Tag() {}

    public Tag(String name, String description, boolean isExplicit) {
        this.name = name;
        this.description = description;
        this.isExplicit = isExplicit;
    }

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

    public boolean isExplicit() {
        return isExplicit;
    }

    public void setExplicit(boolean explicit) {
        isExplicit = explicit;
    }

    @Override
    public String toString() {
        return "Tag{" +
            "id=" + id +
            ", name='" + name + '\'' +
            ", description='" + description + '\'' +
            ", isExplicit=" + isExplicit +
            '}';
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Tag tag)) return false;
        return Objects.equals(id, tag.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}

package com.writerbubble.draftcircle.models.users;

import com.writerbubble.draftcircle.models.base.BaseEntity;
import com.writerbubble.draftcircle.models.fanfics.FanficDescription;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


/**
 * Represents the public author profile associated with a single user.
 * Contains author bio, social accounts, profile picture, and fanfics.
 */
@Entity
@Table(name = "author_profiles", indexes = @Index(name = "idx_author_user", columnList = "user_id", unique = true))
public class AuthorProfile extends BaseEntity {

    /**
     * The ID of the author.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * <p>Title to refer to the author by. Required. Set on the username by default.</p>
     */
    @NotBlank(message = "Title must not be blank")
    @Size(max = 100, message = "Title must not exceed 100 characters")
    @Column(nullable = false)
    private String title;

    /**
     * <p>A short description for the author to refer themselves by.</p>
     */
    @Column(columnDefinition = "TEXT")
    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    private String description;

    /**
     * <p>An attached unit displaying the author's social presence on the web.</p>
     */
    @Embedded
    private SocialAccount socialAccount;

    @Column(name = "profile_picture_url")
    private String profilePictureUrl;

    @Column(name = "pronouns")
    @Size(max = 50, message = "Pronouns must not exceed 50 characters")
    private String pronouns;

    // Relationships
    /**
     * <p>The user account associated with the author. Only the current author can access it.</p>
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    @JsonIgnore
    private User user;

    /**
     * <p>Published stories. Can be left empty.</p>
     */
    @OneToMany(mappedBy = "author", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<FanficDescription> writtenFanfics = new ArrayList<>();

    // Constructors
    public AuthorProfile() {}

    public AuthorProfile(User user) {
        this.user = user;
        this.title = user.getUsername(); // Default title as username
        this.socialAccount = new SocialAccount();
    }

    // Prepersist
    @PrePersist
    public void prePersist() {
        if (title == null && user != null) {
            this.title = user.getUsername();
        }
        if (socialAccount == null) {
            this.socialAccount = new SocialAccount();
        }
    }


    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public SocialAccount getSocialAccount() { return socialAccount; }
    public void setSocialAccount(SocialAccount socialAccount) { this.socialAccount = socialAccount; }

    public String getProfilePictureUrl() { return profilePictureUrl; }
    public void setProfilePictureUrl(String profilePictureUrl) { this.profilePictureUrl = profilePictureUrl; }

    public String getPronouns() { return pronouns; }
    public void setPronouns(String pronouns) { this.pronouns = pronouns; }


    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public List<FanficDescription> getWrittenFanfics() { return writtenFanfics; }
    public void setWrittenFanfics(List<FanficDescription> writtenFanfics) { this.writtenFanfics = writtenFanfics; }

    // Relationship management
    public void addFanfic(FanficDescription fanfic) {
        writtenFanfics.add(fanfic);
        fanfic.setAuthor(this);
    }

    public void removeFanfic(FanficDescription fanfic) {
        writtenFanfics.remove(fanfic);
        fanfic.setAuthor(null);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AuthorProfile that)) return false;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}

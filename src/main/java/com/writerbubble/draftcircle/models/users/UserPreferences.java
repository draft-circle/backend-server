package com.writerbubble.draftcircle.models.users;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.writerbubble.draftcircle.models.base.BaseEntity;
import com.writerbubble.draftcircle.models.fanfics.FanficDescription;
import jakarta.persistence.*;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * <p>The user's personal preferences.</p>
 * <p>Only the current user can access and modify those.</p>
 */
@Entity
@Table(name = "user_preferences")
public class UserPreferences extends BaseEntity {
    /**
     * <p>The ID of the object.</p>
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Relationships
    /**
     * <p>The associated user.</p>
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    @JsonIgnore
    private User user;

    /**
     * <p>Allows explicit content. Can't be turned on when the user is under 18.</p>
     */
    @Column(name = "allow_explicit")
    private boolean allowExplicit;

    // Muted content
    /**
     * <p>List of muted tags.</p>
     * <p>Browsing for fics on the main page or during a search will automatically exclude these tags from the
     * returned list.</p>
     */
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "user_muted_tags", joinColumns = @JoinColumn(name = "user_preferences_id"))
    @Column(name = "tag_name")
    private Set<String> mutedTags = new HashSet<>();

    /**
     * <p>List of muted fandoms.</p>
     * <p>Browsing for fics on the main page or during a search will automatically exclude these fandoms from the
     * returned list.</p>
     */
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "user_muted_fandoms", joinColumns = @JoinColumn(name = "user_preferences_id"))
    @Column(name = "fandom_name")
    private Set<String> mutedFandoms = new HashSet<>();

    /**
     * <p>List of muted characters.</p>
     * <p>Browsing for fics on the main page or during a search will automatically exclude these characters from the
     * returned list.</p>
     */
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "user_muted_characters", joinColumns = @JoinColumn(name = "user_preferences_id"))
    @Column(name = "character_name")
    private Set<String> mutedCharacters = new HashSet<>();

    /**
     * <p>List of muted ships.</p>
     * <p>Browsing for fics on the main page or during a search will automatically exclude these ships from the
     * returned list.</p>
     */
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "user_muted_ships", joinColumns = @JoinColumn(name = "user_preferences_id"))
    @Column(name = "ship_name")
    private Set<String> mutedShips = new HashSet<>();

    // Bookmarked and favorite content
    /**
     * <p>List of bookmarked fanfics.</p>
     * <p>Bookmarked stories are sorted by their latest update and provide easy access to the stories the author
     * appreciated.</p>
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "user_bookmarked_stories",
            joinColumns = @JoinColumn(name = "user_preferences_id"),
            inverseJoinColumns = @JoinColumn(name = "fanfic_id")
    )
    private Set<FanficDescription> bookmarkedStories = new HashSet<>();

    /**
     * <p>List of favorite tags.</p>
     * <p>Favorite tags are easily accessed through the user's main menu and they can browse any kind of story based
     * on that tag.</p>
     */
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "user_favorite_tags", joinColumns = @JoinColumn(name = "user_preferences_id"))
    @Column(name = "tag_name")
    private Set<String> favoriteTags = new HashSet<>();

    /**
     * <p>List of favorite fandoms.</p>
     * <p>Favorite fandoms are easily accessed through the user's main menu and they can browse any kind of story based
     * on that fandom.</p>
     */
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "user_favorite_fandoms", joinColumns = @JoinColumn(name = "user_preferences_id"))
    @Column(name = "fandom_name")
    private Set<String> favoriteFandoms = new HashSet<>();

    /**
     * <p>List of favorite characters.</p>
     * <p>Favorite characters are easily accessed through the user's main menu and they can browse any kind of story based
     * on that character.</p>
     */
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "user_favorite_characters", joinColumns = @JoinColumn(name = "user_preferences_id"))
    @Column(name = "character_name")
    private Set<String> favoriteCharacters = new HashSet<>();

    /**
     * <p>List of favorite ships.</p>
     * <p>Favorite ships are easily accessed through the user's main menu and they can browse any kind of story based
     * on that ship.</p>
     * <p>Ships can also be an easy coverage for a character search, but might exclude gen stories</p>
     */
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "user_favorite_ships", joinColumns = @JoinColumn(name = "user_preferences_id"))
    @Column(name = "ship_name")
    private Set<String> favoriteShips = new HashSet<>();

    // User relationships
    /**
     * <p>List of user blocked by the current user.</p>
     * <p>The current user won't see their works, and the blocked users themselves can't bookmark, interact, comment
     * or even see the current user's AuthorProfile.</p>
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "user_blocked_users",
            joinColumns = @JoinColumn(name = "user_preferences_id"),
            inverseJoinColumns = @JoinColumn(name = "blocked_user_id")
    )
    private Set<User> blockedUsers = new HashSet<>();

    /**
     * <p>List of friends.</p>
     * <p>Friends can accept private messages between each other.</p>
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "user_friends",
            joinColumns = @JoinColumn(name = "user_preferences_id"),
            inverseJoinColumns = @JoinColumn(name = "friend_user_id")
    )
    private Set<User> friends = new HashSet<>();

    // Constructors
    public UserPreferences() {}

    public UserPreferences(User user, Clock clock) {
        this.user = user;
        this.allowExplicit = !user.isMinor(clock); // one-time enforcement
    }


    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }


    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    // Muted content getters and setters
    public Set<String> getMutedTags() { return mutedTags; }
    public void setMutedTags(Set<String> mutedTags) { this.mutedTags = mutedTags; }

    public Set<String> getMutedFandoms() { return mutedFandoms; }
    public void setMutedFandoms(Set<String> mutedFandoms) { this.mutedFandoms = mutedFandoms; }

    public Set<String> getMutedCharacters() { return mutedCharacters; }
    public void setMutedCharacters(Set<String> mutedCharacters) { this.mutedCharacters = mutedCharacters; }

    public Set<String> getMutedShips() { return mutedShips; }
    public void setMutedShips(Set<String> mutedShips) { this.mutedShips = mutedShips; }

    // Bookmarked and favorite content getters and setters
    public Set<FanficDescription> getBookmarkedStories() { return bookmarkedStories; }
    public void setBookmarkedStories(Set<FanficDescription> bookmarkedStories) { this.bookmarkedStories = bookmarkedStories; }

    public Set<String> getFavoriteTags() { return favoriteTags; }
    public void setFavoriteTags(Set<String> favoriteTags) { this.favoriteTags = favoriteTags; }

    public Set<String> getFavoriteFandoms() { return favoriteFandoms; }
    public void setFavoriteFandoms(Set<String> favoriteFandoms) { this.favoriteFandoms = favoriteFandoms; }

    public Set<String> getFavoriteCharacters() { return favoriteCharacters; }
    public void setFavoriteCharacters(Set<String> favoriteCharacters) { this.favoriteCharacters = favoriteCharacters; }

    public Set<String> getFavoriteShips() { return favoriteShips; }
    public void setFavoriteShips(Set<String> favoriteShips) { this.favoriteShips = favoriteShips; }

    // User relationships getters and setters
    public Set<User> getBlockedUsers() { return blockedUsers; }
    public void setBlockedUsers(Set<User> blockedUsers) { this.blockedUsers = blockedUsers; }

    public Set<User> getFriends() { return friends; }
    public void setFriends(Set<User> friends) { this.friends = friends; }

    public boolean isAllowExplicit() {
        return allowExplicit;
    }

    public void setAllowExplicit(boolean allowExplicit) {
        this.allowExplicit = allowExplicit;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserPreferences)) return false;
        return id != null && id.equals(((UserPreferences) o).id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }



    public void addBookmarkedStory(FanficDescription fanfic) {
        bookmarkedStories.add(fanfic);
    }

    public void blockUser(User user) {
        blockedUsers.add(user);
    }

    public boolean isTagMuted(String tag) {
        return mutedTags.contains(tag);
    }

    public boolean isFandomFavorited(String fandom) {
        return favoriteFandoms.contains(fandom);
    }

    public void unblockUser(User user) {
        blockedUsers.remove(user);
    }

    public void removeBookmarkedStory(FanficDescription fanfic) {
        bookmarkedStories.remove(fanfic);
    }
}

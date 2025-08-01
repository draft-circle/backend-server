package com.writerbubble.draftcircle.enums;


/**
 * Different types of fandom categories
 * The first argument represents the value stored in database while
 * the second one represents the display name.
 *
 * <p><code>ORIGINAL</code> means the fandom is associated to no other work.</p>
 */
public enum FandomCategories {
    ANIME_MANGA("animanga", "Anime/Manga"),
    VIDEO_GAMES("video_games", "Video games"),
    LITERATURE("literature", "Literature"),
    MOVIES("movies", "Movies"),
    TV_SERIES("tv_series", "TV Series"),
    CARTOONS("cartoons", "Cartoons"),
    COMICS("comics", "Comics"),
    PLAYS("plays", "Plays"),
    MUSIC("music", "Music"),
    SPORTS("sports", "Sports"),
    OTHER("other", "Other"),
    WEB("web", "Web Series"),
    ORIGINAL("original", "Original");

    private final String value;
    private final String displayName;

    FandomCategories(String value, String displayName) {
        this.value = value;
        this.displayName = displayName;
    }

    public String getValue() {
        return value;
    }

    public String getDisplayName() {
        return displayName;
    }


}

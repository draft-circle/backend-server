package com.writerbubble.draftcircle.enums;

/**
 * <p>Rating of fanfic. Based over <a href="https://www.fictionratings.com/">FictionRatings</a>'s metric.</p>
 *
 * <ol>
 * <li><b>K:</b> Content suitable for most ages, usually those aged five and older. It should be free of coarse language, violence, and adult themes. Equivalent to G</li>
 * <li><b>K+:</b> Some content may not be suitable for young children, usually those below nine years of age. There may be minor violence without serious injury, mild suggestive material, or minor coarse language that is justified by context. Equivalent to PG</li>
 * <li><b>T:</b> Contains content not suitable for children. Suitable for teens, 13 years and older. May contain moderate violence, coarse language, suggestive material, and/or adult themes such as drug addiction that are contextually justified. Equivalent to PG-13</li>
 * <li><b>M:</b> Contains content suitable for mature teens and older only. Not suitable for children below 16 years. May contain non-explicit adult themes, references to (sexual) violence, frequent or strong coarse language or drug use. Equivalent to R</li>
 * <li><b>MA:</b> Contains explicit content suitable for mature adults only. May contain explicit sexual language and adult themes. Content rated MA is strictly forbidden on FanFiction. Equivalent to NC-17</li>
 * </ol>
 */
public enum FanficRating {
    GENERAL("K", "G"),
    GENERAL_PLUS("K+", "PG"),
    TEEN("T", "PG-13"),
    MATURE("M", "R"),
    EXPLICIT("MA", "NC-17");

    private final String mainDenomination;
    private final String equivalent;

    FanficRating(String mainDenomination, String equivalent) {
        this.mainDenomination = mainDenomination;
        this.equivalent = equivalent;
    }

    public String getMainDenomination() {
        return mainDenomination;
    }

    public String getEquivalent() {
        return equivalent;
    }
}

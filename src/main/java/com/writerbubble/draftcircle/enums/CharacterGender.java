package com.writerbubble.draftcircle.enums;

/**
 * <p>The character's gender</p>
 */
public enum CharacterGender {
    MALE("m","Male"),
    FEMALE("f","Female"),
    NON_BINARY("nb","Non-Binary"),
    OTHER("o","Other"),
    UNKNOWN("u","Unknown");

    private final String databaseValue;
    private final String literalValue;

    CharacterGender(String databaseValue, String literalValue) {
        this.databaseValue = databaseValue;
        this.literalValue = literalValue;
    }

    public String getDatabaseValue() {
        return databaseValue;
    }

    public String getLiteralValue() {
        return literalValue;
    }
}

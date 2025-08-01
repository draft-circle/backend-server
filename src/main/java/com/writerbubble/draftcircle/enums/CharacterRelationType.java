package com.writerbubble.draftcircle.enums;

public enum CharacterRelationType {
    PLATONIC("platonic", "Platonic"),
    ROMANTIC("romantic","Romantic");

    private final String databaseValue;
    private final String exposedValue;

    CharacterRelationType(String databaseValue, String exposedValue) {
        this.databaseValue = databaseValue;
        this.exposedValue = exposedValue;
    }

    public String getDatabaseValue() {
        return databaseValue;
    }
    public String getExposedValue() {
        return exposedValue;
    }
}

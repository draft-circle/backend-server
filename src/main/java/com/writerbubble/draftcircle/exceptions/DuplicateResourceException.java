package com.writerbubble.draftcircle.exceptions;

/**
 * <p>Used to indicate an item with the same resource has already been found in the persistence source.</p>
 */
public class DuplicateResourceException extends RuntimeException {
    private final String field;
    private final String value;

    public DuplicateResourceException(String field, String value) {
        super(String.format("%s '%s' already exists", field, value));
        this.field = field;
        this.value = value;
    }

    public String getField() {
        return field;
    }

    public String getValue() {
        return value;
    }
}

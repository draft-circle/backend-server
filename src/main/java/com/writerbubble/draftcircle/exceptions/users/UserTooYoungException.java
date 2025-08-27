package com.writerbubble.draftcircle.exceptions.users;

/**
 * Thrown when the user is too young to register.
 */
public class UserTooYoungException extends RuntimeException {

    public UserTooYoungException() {
        super("User must be at least 13 years old to register");
    }

    public UserTooYoungException(String message) {
        super(message);
    }

    public UserTooYoungException(int userAge) {
        super(String.format("User (%d yo) must be at least 13 years old to register", userAge));
    }

    public UserTooYoungException(String message, Throwable cause) {
        super(message, cause);
    }
}
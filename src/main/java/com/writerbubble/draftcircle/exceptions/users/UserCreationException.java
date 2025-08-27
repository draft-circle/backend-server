package com.writerbubble.draftcircle.exceptions.users;

/**
 * Thrown when the user in Keycloak can't be created
 */
public class UserCreationException extends RuntimeException {
    public UserCreationException(String errorCreatingUser) {
    }
}

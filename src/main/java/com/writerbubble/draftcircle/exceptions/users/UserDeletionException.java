package com.writerbubble.draftcircle.exceptions.users;

public class UserDeletionException extends RuntimeException {
    public UserDeletionException(String errorDeletingUser) {
        super(errorDeletingUser);
    }
}

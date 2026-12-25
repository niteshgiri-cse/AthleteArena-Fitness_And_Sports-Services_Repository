package com.fitness.userService.exception;

public class UserProfileAlreadyExistsException
        extends RuntimeException {

    public UserProfileAlreadyExistsException(String message) {
        super(message);
    }
}
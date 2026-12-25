package com.fitness.AuthService.exceptions;
public class UserProfileCreationException
        extends RuntimeException {

    public UserProfileCreationException(String message) {
        super(message);
    }
}
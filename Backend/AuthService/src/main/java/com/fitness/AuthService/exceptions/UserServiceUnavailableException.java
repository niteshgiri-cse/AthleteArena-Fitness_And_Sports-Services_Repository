package com.fitness.AuthService.exceptions;

public class UserServiceUnavailableException
        extends RuntimeException {

    public UserServiceUnavailableException(String message) {
        super(message);
    }
}
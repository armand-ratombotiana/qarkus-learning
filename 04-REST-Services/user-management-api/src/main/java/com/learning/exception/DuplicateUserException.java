package com.learning.exception;

/**
 * Exception thrown when attempting to create a duplicate user
 */
public class DuplicateUserException extends RuntimeException {

    public DuplicateUserException(String field, String value) {
        super("User already exists with " + field + ": " + value);
    }
}

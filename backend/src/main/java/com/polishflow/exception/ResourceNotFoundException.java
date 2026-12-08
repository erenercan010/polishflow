package com.polishflow.exception;

/** Thrown by services when something does not exist (or belongs to another user). -> 404 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}

package com.polishflow.exception;

/** Thrown by services when something already exists, e.g. an email address. -> 409 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}

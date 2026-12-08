package com.polishflow.exception;

/**
 * Thrown when login fails. -> 401
 * The message is deliberately the same for "unknown email" and "wrong
 * password", so an attacker cannot find out which emails are registered.
 */
public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("Invalid email or password");
    }
}

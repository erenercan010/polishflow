package com.polishflow.exception;

/**
 * Machine-readable reason for an error. The frontend translates these codes
 * into Turkish (and later other languages), so the API itself stays
 * language-neutral.
 */
public enum ErrorCode {
    VALIDATION_FAILED,
    MALFORMED_REQUEST,
    INVALID_CREDENTIALS,
    UNAUTHORIZED,
    NOT_FOUND,
    METHOD_NOT_ALLOWED,
    EMAIL_TAKEN,
    USERNAME_TAKEN,
    VOCABULARY_DUPLICATE,
    CONFLICT,
    INTERNAL_ERROR
}

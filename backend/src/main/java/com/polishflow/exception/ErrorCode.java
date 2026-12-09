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
    CONFLICT,
    /** The user has to choose a level before lessons can be given. */
    LEVEL_NOT_SELECTED,
    /** The card is not due for review yet (for example a double-submitted answer). */
    REVIEW_NOT_DUE,
    /** A quiz needs a few learned words to ask about and to use as wrong options. */
    NOT_ENOUGH_WORDS,
    AI_DISABLED,
    AI_UNAVAILABLE,
    AI_LIMIT_REACHED,
    TTS_DISABLED,
    TTS_UNAVAILABLE,
    TTS_LIMIT_REACHED,
    INTERNAL_ERROR
}

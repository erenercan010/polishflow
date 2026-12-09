package com.polishflow.exception;

public class TtsLimitReachedException extends RuntimeException {

    public TtsLimitReachedException(int limit) {
        super("Daily limit of " + limit + " new pronunciations reached");
    }
}

package com.polishflow.exception;

public class AiLimitReachedException extends RuntimeException {

    public AiLimitReachedException(int limit) {
        super("Daily limit of " + limit + " new AI explanations reached");
    }
}

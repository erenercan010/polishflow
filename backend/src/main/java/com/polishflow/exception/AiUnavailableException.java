package com.polishflow.exception;

public class AiUnavailableException extends RuntimeException {

    public AiUnavailableException() {
        super("The AI service could not answer; try again later");
    }
}

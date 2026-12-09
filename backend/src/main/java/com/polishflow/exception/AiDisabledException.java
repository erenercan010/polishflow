package com.polishflow.exception;

public class AiDisabledException extends RuntimeException {

    public AiDisabledException() {
        super("AI explanations are not configured on this server");
    }
}

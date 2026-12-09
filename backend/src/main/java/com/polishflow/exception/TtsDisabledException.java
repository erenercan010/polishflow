package com.polishflow.exception;

public class TtsDisabledException extends RuntimeException {

    public TtsDisabledException() {
        super("Polish speech is not configured on this server");
    }
}

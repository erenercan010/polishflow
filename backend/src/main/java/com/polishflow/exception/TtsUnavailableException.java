package com.polishflow.exception;

public class TtsUnavailableException extends RuntimeException {

    public TtsUnavailableException() {
        super("The speech service could not answer; try again later");
    }
}

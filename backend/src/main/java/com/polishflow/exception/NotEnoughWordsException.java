package com.polishflow.exception;

public class NotEnoughWordsException extends RuntimeException {

    public NotEnoughWordsException(int minimum) {
        super("At least " + minimum + " learned words are needed for a quiz");
    }
}

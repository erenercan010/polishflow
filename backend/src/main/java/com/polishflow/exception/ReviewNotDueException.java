package com.polishflow.exception;

public class ReviewNotDueException extends RuntimeException {

    public ReviewNotDueException() {
        super("This card is not due for review");
    }
}

package com.polishflow.exception;

/** Lessons depend on the level, so they cannot be given before one is chosen. */
public class LevelNotSelectedException extends RuntimeException {

    public LevelNotSelectedException() {
        super("Choose a level first");
    }
}

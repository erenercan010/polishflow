package com.polishflow.entity;

/**
 * The four answers a learner can give after seeing a card. SM-2 itself works
 * with a quality score from 0 to 5; these map onto that scale.
 */
public enum ReviewRating {
    /** Did not know it. */
    AGAIN(1),
    /** Knew it, but only with real effort. */
    HARD(3),
    /** Knew it after a moment. */
    GOOD(4),
    /** Knew it immediately. */
    EASY(5);

    private final int quality;

    ReviewRating(int quality) {
        this.quality = quality;
    }

    public int quality() {
        return quality;
    }
}

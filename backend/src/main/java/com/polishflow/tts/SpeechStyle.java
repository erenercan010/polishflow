package com.polishflow.tts;

/**
 * How a text is spoken. A single word is read a little slower and clearly; a
 * phrase or sentence keeps natural conversational speed so that its melody
 * and rhythm stay intact. Both have a slower variant for learners.
 *
 * <p>The rate is applied by the speech engine itself (SSML prosody), so a
 * slower version is re-spoken more slowly, not a stretched recording.
 */
public enum SpeechStyle {

    WORD_NORMAL("-10%"),
    WORD_SLOW("-35%"),
    SENTENCE_NORMAL("0%"),
    SENTENCE_SLOW("-25%");

    private final String rate;

    SpeechStyle(String rate) {
        this.rate = rate;
    }

    /** SSML prosody rate, relative to the voice's natural speed. */
    public String rate() {
        return rate;
    }

    /** One word (no spaces) is a word; anything longer is spoken as a sentence. */
    public static SpeechStyle of(String text, boolean slow) {
        boolean singleWord = !text.strip().contains(" ");
        if (singleWord) {
            return slow ? WORD_SLOW : WORD_NORMAL;
        }
        return slow ? SENTENCE_SLOW : SENTENCE_NORMAL;
    }
}

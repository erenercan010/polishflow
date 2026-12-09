package com.polishflow.tts;

/** Turns Polish text into speech. Implemented by a cloud neural voice. */
public interface SpeechSynthesizer {

    /** False when no provider is configured. */
    boolean isEnabled();

    /** The exact voice used, e.g. {@code pl-PL-ZofiaNeural}; part of the cache key. */
    String voice();

    /**
     * @return MP3 audio
     * @throws com.polishflow.exception.TtsUnavailableException when the provider fails
     */
    byte[] synthesize(String text, SpeechStyle style);
}

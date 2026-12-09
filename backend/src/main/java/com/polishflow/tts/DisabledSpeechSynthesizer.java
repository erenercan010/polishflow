package com.polishflow.tts;

import com.polishflow.exception.TtsDisabledException;

/** Used when no Azure key is set; the browser then decides what it can do. */
public class DisabledSpeechSynthesizer implements SpeechSynthesizer {

    @Override
    public boolean isEnabled() {
        return false;
    }

    @Override
    public String voice() {
        return "none";
    }

    @Override
    public byte[] synthesize(String text, SpeechStyle style) {
        throw new TtsDisabledException();
    }
}

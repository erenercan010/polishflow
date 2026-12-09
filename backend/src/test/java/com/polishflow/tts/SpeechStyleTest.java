package com.polishflow.tts;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SpeechStyleTest {

    @Test
    void aSingleWordIsSpokenAsAWord() {
        assertThat(SpeechStyle.of("przeziębienie", false)).isEqualTo(SpeechStyle.WORD_NORMAL);
        assertThat(SpeechStyle.of(" źródło ", true)).isEqualTo(SpeechStyle.WORD_SLOW);
    }

    @Test
    void anythingLongerKeepsSentenceRhythm() {
        assertThat(SpeechStyle.of("Dziękuję bardzo.", false)).isEqualTo(SpeechStyle.SENTENCE_NORMAL);
        assertThat(SpeechStyle.of("Cześć, jak się masz?", true)).isEqualTo(SpeechStyle.SENTENCE_SLOW);
    }

    @Test
    void sentencesKeepNaturalSpeedAndSlowIsAlwaysSlower() {
        assertThat(SpeechStyle.SENTENCE_NORMAL.rate()).isEqualTo("0%");
        assertThat(SpeechStyle.WORD_SLOW.rate()).isEqualTo("-35%");
        assertThat(SpeechStyle.SENTENCE_SLOW.rate()).isEqualTo("-25%");
    }
}

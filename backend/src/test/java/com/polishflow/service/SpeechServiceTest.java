package com.polishflow.service;

import com.polishflow.entity.TtsAudio;
import com.polishflow.exception.TtsDisabledException;
import com.polishflow.exception.TtsLimitReachedException;
import com.polishflow.repository.TtsAudioRepository;
import com.polishflow.repository.UserRepository;
import com.polishflow.tts.SpeechStyle;
import com.polishflow.tts.SpeechSynthesizer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SpeechServiceTest {

    private static final ZoneId WARSAW = ZoneId.of("Europe/Warsaw");
    private static final byte[] MP3 = {1, 2, 3};

    private final SpeechSynthesizer synthesizer = mock(SpeechSynthesizer.class);
    private final TtsAudioRepository repository = mock(TtsAudioRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final Clock clock = Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), WARSAW);
    private SpeechService service;

    @BeforeEach
    void setUp() {
        when(synthesizer.isEnabled()).thenReturn(true);
        when(synthesizer.voice()).thenReturn("pl-PL-ZofiaNeural");
        when(repository.findByCacheKey(anyString())).thenReturn(Optional.empty());
        service = new SpeechService(synthesizer, repository, userRepository, clock, 2);
    }

    @Test
    void storedAudioIsServedWithoutCallingTheProvider() {
        TtsAudio stored = new TtsAudio("k", "pl-PL-ZofiaNeural", SpeechStyle.WORD_NORMAL, "kawa", MP3, null);
        when(repository.findByCacheKey(SpeechService.cacheKey("pl-PL-ZofiaNeural", SpeechStyle.WORD_NORMAL, "kawa")))
                .thenReturn(Optional.of(stored));

        assertThat(service.speak(7L, "  kawa ", false)).isEqualTo(MP3);
        verify(synthesizer, never()).synthesize(anyString(), any());
    }

    @Test
    void newAudioIsGeneratedOnceAndStored() {
        when(synthesizer.synthesize("Dziękuję bardzo.", SpeechStyle.SENTENCE_SLOW)).thenReturn(MP3);

        assertThat(service.speak(7L, "Dziękuję   bardzo.", true)).isEqualTo(MP3);

        ArgumentCaptor<TtsAudio> saved = ArgumentCaptor.forClass(TtsAudio.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue().getCacheKey())
                .isEqualTo(SpeechService.cacheKey("pl-PL-ZofiaNeural", SpeechStyle.SENTENCE_SLOW, "Dziękuję bardzo."));
    }

    @Test
    void theDailyLimitOnlyStopsNewGenerations() {
        Instant startOfDay = Instant.parse("2026-12-08T23:00:00Z");
        when(repository.countByRequestedByIdAndCreatedAtGreaterThanEqual(7L, startOfDay)).thenReturn(2L);

        assertThatThrownBy(() -> service.speak(7L, "kawa", false)).isInstanceOf(TtsLimitReachedException.class);
        verify(synthesizer, never()).synthesize(anyString(), any());
    }

    @Test
    void aSimultaneousSaveStillReturnsTheAudio() {
        when(synthesizer.synthesize(eq("kawa"), any())).thenReturn(MP3);
        when(repository.save(any())).thenThrow(new DataIntegrityViolationException("duplicate"));

        assertThat(service.speak(7L, "kawa", false)).isEqualTo(MP3);
    }

    @Test
    void withoutAProviderNothingIsGenerated() {
        when(synthesizer.isEnabled()).thenReturn(false);

        assertThatThrownBy(() -> service.speak(7L, "kawa", false)).isInstanceOf(TtsDisabledException.class);
        verify(repository, never()).findByCacheKey(anyString());
    }

    @Test
    void polishLettersWrittenTwoWaysShareOneCacheEntry() {
        String composed = "żółć";            // żółć as single characters
        String decomposed = "żółć";        // the same with combining accents

        assertThat(SpeechService.normalize(decomposed)).isEqualTo(composed);
    }

    @Test
    void differentSpeedsAndVoicesAreDifferentEntries() {
        assertThat(SpeechService.cacheKey("pl-PL-ZofiaNeural", SpeechStyle.WORD_NORMAL, "kawa"))
                .isNotEqualTo(SpeechService.cacheKey("pl-PL-ZofiaNeural", SpeechStyle.WORD_SLOW, "kawa"))
                .isNotEqualTo(SpeechService.cacheKey("pl-PL-MarekNeural", SpeechStyle.WORD_NORMAL, "kawa"))
                .hasSize(64);
    }
}

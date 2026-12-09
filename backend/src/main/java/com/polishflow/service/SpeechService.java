package com.polishflow.service;

import com.polishflow.entity.TtsAudio;
import com.polishflow.exception.TtsDisabledException;
import com.polishflow.exception.TtsLimitReachedException;
import com.polishflow.repository.TtsAudioRepository;
import com.polishflow.repository.UserRepository;
import com.polishflow.tts.SpeechStyle;
import com.polishflow.tts.SpeechSynthesizer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.Normalizer;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HexFormat;

/**
 * Pronunciation audio. Every text is synthesized once per voice and speed and
 * stored, so the same word never costs twice and plays instantly afterwards.
 * Only new generations count towards a user's daily limit.
 *
 * <p>Not {@code @Transactional}: no database transaction stays open while
 * waiting for the speech service.
 */
@Service
public class SpeechService {

    public static final int MAX_TEXT_LENGTH = 300;

    private final SpeechSynthesizer synthesizer;
    private final TtsAudioRepository audioRepository;
    private final UserRepository userRepository;
    private final Clock clock;
    private final int dailyLimit;

    public SpeechService(SpeechSynthesizer synthesizer, TtsAudioRepository audioRepository,
                         UserRepository userRepository, Clock clock,
                         @Value("${app.tts.daily-limit}") int dailyLimit) {
        this.synthesizer = synthesizer;
        this.audioRepository = audioRepository;
        this.userRepository = userRepository;
        this.clock = clock;
        this.dailyLimit = dailyLimit;
    }

    public boolean isEnabled() {
        return synthesizer.isEnabled();
    }

    public String voice() {
        return synthesizer.voice();
    }

    /** @return MP3 audio of the text in natural Polish */
    public byte[] speak(Long userId, String rawText, boolean slow) {
        if (!synthesizer.isEnabled()) {
            throw new TtsDisabledException();
        }
        String text = normalize(rawText);
        SpeechStyle style = SpeechStyle.of(text, slow);
        String key = cacheKey(synthesizer.voice(), style, text);

        var stored = audioRepository.findByCacheKey(key);
        if (stored.isPresent()) {
            return stored.get().getAudio();
        }

        Instant startOfToday = LocalDate.now(clock).atStartOfDay(clock.getZone()).toInstant();
        if (audioRepository.countByRequestedByIdAndCreatedAtGreaterThanEqual(userId, startOfToday) >= dailyLimit) {
            throw new TtsLimitReachedException(dailyLimit);
        }

        byte[] audio = synthesizer.synthesize(text, style);
        try {
            audioRepository.save(new TtsAudio(key, synthesizer.voice(), style, text, audio,
                    userRepository.getReferenceById(userId)));
        } catch (DataIntegrityViolationException e) {
            // Someone stored the same audio at the same moment; ours is identical.
        }
        return audio;
    }

    /**
     * NFC keeps every Polish letter (ą, ć, ę, ł, ń, ó, ś, ź, ż) as one
     * character however the browser sent it, so "ż" typed two ways is still
     * one cache entry. Spaces are tidied; nothing else is changed.
     */
    static String normalize(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFC).strip().replaceAll("\\s+", " ");
    }

    static String cacheKey(String voice, SpeechStyle style, String text) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest((voice + "|" + style + "|" + text).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is always available", e);
        }
    }
}

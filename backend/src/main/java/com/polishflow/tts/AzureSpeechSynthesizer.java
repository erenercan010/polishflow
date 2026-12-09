package com.polishflow.tts;

import com.polishflow.exception.TtsUnavailableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.nio.charset.StandardCharsets;

/**
 * Azure AI Speech neural text-to-speech over its REST API.
 *
 * <p>The text is wrapped in SSML that names the Polish voice and the
 * {@code pl-PL} language explicitly, so the engine never guesses the
 * language from the spelling. Only the speaking rate is adjusted; pitch and
 * melody are left to the neural voice, which is what makes it sound natural.
 */
public class AzureSpeechSynthesizer implements SpeechSynthesizer {

    private static final Logger log = LoggerFactory.getLogger(AzureSpeechSynthesizer.class);

    /** 24 kHz mono MP3 at 48 kbit/s: clear speech, about 6 KB per second. */
    static final String OUTPUT_FORMAT = "audio-24khz-48kbitrate-mono-mp3";

    private final RestClient client;
    private final String voice;

    /**
     * @param client a RestClient whose base URL is the region's TTS endpoint,
     *               e.g. {@code https://westeurope.tts.speech.microsoft.com}
     */
    public AzureSpeechSynthesizer(RestClient client, String voice) {
        if (!voice.startsWith("pl-PL-")) {
            // Never read Polish with a voice of another language.
            throw new IllegalArgumentException("TTS voice must be a pl-PL voice, got " + voice);
        }
        this.client = client;
        this.voice = voice;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    @Override
    public String voice() {
        return voice;
    }

    @Override
    public byte[] synthesize(String text, SpeechStyle style) {
        try {
            byte[] audio = client.post()
                    .uri("/cognitiveservices/v1")
                    .contentType(MediaType.valueOf("application/ssml+xml"))
                    .header("X-Microsoft-OutputFormat", OUTPUT_FORMAT)
                    .header("User-Agent", "PolishFlow")
                    .body(ssml(text, style).getBytes(StandardCharsets.UTF_8)) // XML default encoding; keeps ą ę ł ż intact
                    .retrieve()
                    .body(byte[].class);
            if (audio == null || audio.length == 0) {
                log.warn("Azure TTS returned no audio");
                throw new TtsUnavailableException();
            }
            return audio;
        } catch (RestClientException e) {
            // The key is sent in a header and never appears in this message.
            log.warn("Azure TTS request failed: {}", e.getMessage());
            throw new TtsUnavailableException();
        }
    }

    String ssml(String text, SpeechStyle style) {
        return "<speak version=\"1.0\" xmlns=\"http://www.w3.org/2001/10/synthesis\" xml:lang=\"pl-PL\">"
                + "<voice name=\"" + voice + "\">"
                + "<lang xml:lang=\"pl-PL\">"
                + "<prosody rate=\"" + style.rate() + "\">" + escapeXml(text) + "</prosody>"
                + "</lang></voice></speak>";
    }

    static String escapeXml(String text) {
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}

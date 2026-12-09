package com.polishflow.tts;

import com.polishflow.exception.TtsUnavailableException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class AzureSpeechSynthesizerTest {

    private static final String BASE = "https://westeurope.tts.speech.microsoft.com";

    @Test
    void sendsPolishSsmlWithTheVoiceAndRate() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE);
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        AzureSpeechSynthesizer synthesizer = new AzureSpeechSynthesizer(builder.build(), "pl-PL-ZofiaNeural");
        byte[] mp3 = {(byte) 0xFF, (byte) 0xF3, 1, 2};

        server.expect(requestTo(BASE + "/cognitiveservices/v1"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Content-Type", "application/ssml+xml"))
                .andExpect(header("X-Microsoft-OutputFormat", "audio-24khz-48kbitrate-mono-mp3"))
                .andExpect(request -> assertThat(((org.springframework.mock.http.client.MockClientHttpRequest) request)
                        .getBodyAsString(StandardCharsets.UTF_8))
                        .contains("xml:lang=\"pl-PL\"")
                        .contains("<voice name=\"pl-PL-ZofiaNeural\">")
                        .contains("<prosody rate=\"-25%\">Żółć, szczęście, źródło, przeziębienie.</prosody>"))
                .andRespond(withSuccess(mp3, MediaType.valueOf("audio/mpeg")));

        byte[] audio = synthesizer.synthesize("Żółć, szczęście, źródło, przeziębienie.", SpeechStyle.SENTENCE_SLOW);

        assertThat(audio).isEqualTo(mp3);
        server.verify();
    }

    @Test
    void polishLettersReachTheProviderAsUtf8() {
        AzureSpeechSynthesizer synthesizer = new AzureSpeechSynthesizer(RestClient.create(), "pl-PL-MarekNeural");
        String ssml = synthesizer.ssml("ą ć ę ł ń ó ś ź ż", SpeechStyle.WORD_NORMAL);

        assertThat(new String(ssml.getBytes(StandardCharsets.UTF_8), StandardCharsets.UTF_8))
                .contains("ą ć ę ł ń ó ś ź ż");
    }

    @Test
    void textCannotBreakOutOfTheSsml() {
        AzureSpeechSynthesizer synthesizer = new AzureSpeechSynthesizer(RestClient.create(), "pl-PL-ZofiaNeural");

        assertThat(synthesizer.ssml("a</prosody><voice name=\"en-US-X\">b & 'c'", SpeechStyle.WORD_NORMAL))
                .contains("a&lt;/prosody&gt;&lt;voice name=&quot;en-US-X&quot;&gt;b &amp; &apos;c&apos;")
                .doesNotContain("en-US-X\">");
    }

    @Test
    void refusesANonPolishVoice() {
        assertThatThrownBy(() -> new AzureSpeechSynthesizer(RestClient.create(), "en-US-JennyNeural"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void providerErrorsBecomeUnavailable() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE);
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        AzureSpeechSynthesizer synthesizer = new AzureSpeechSynthesizer(builder.build(), "pl-PL-ZofiaNeural");
        server.expect(requestTo(BASE + "/cognitiveservices/v1")).andRespond(withServerError());

        assertThatThrownBy(() -> synthesizer.synthesize("Cześć", SpeechStyle.WORD_NORMAL))
                .isInstanceOf(TtsUnavailableException.class);
    }

    @Test
    void anUnreachableServerBecomesUnavailable() {
        AzureSpeechSynthesizer synthesizer = new AzureSpeechSynthesizer(
                RestClient.builder().baseUrl("http://127.0.0.1:9").build(), "pl-PL-ZofiaNeural");

        assertThatThrownBy(() -> synthesizer.synthesize("Cześć", SpeechStyle.WORD_NORMAL))
                .isInstanceOf(TtsUnavailableException.class);
    }
}

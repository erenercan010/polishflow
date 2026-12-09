package com.polishflow.config;

import com.polishflow.tts.AzureSpeechSynthesizer;
import com.polishflow.tts.DisabledSpeechSynthesizer;
import com.polishflow.tts.SpeechSynthesizer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

/**
 * Natural Polish speech with Azure AI Speech. Optional: without
 * AZURE_SPEECH_KEY the app runs normally and the browser uses a Polish voice
 * of its own if it has one. The key is only read here, on the server.
 */
@Configuration
public class TtsConfig {

    private static final Logger log = LoggerFactory.getLogger(TtsConfig.class);

    @Bean
    public SpeechSynthesizer speechSynthesizer(RestClient.Builder builder,
                                               @Value("${app.tts.azure.key:}") String key,
                                               @Value("${app.tts.azure.region:}") String region,
                                               @Value("${app.tts.voice}") String voice) {
        if (key.isBlank() || region.isBlank()) {
            log.info("AZURE_SPEECH_KEY / AZURE_SPEECH_REGION not set: server-side Polish speech is switched off");
            return new DisabledSpeechSynthesizer();
        }
        if (!region.matches("[a-z0-9]+")) {
            throw new IllegalStateException("AZURE_SPEECH_REGION must look like 'westeurope', got: " + region);
        }
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(5));
        requestFactory.setReadTimeout(Duration.ofSeconds(15));
        RestClient client = builder
                .baseUrl("https://" + region + ".tts.speech.microsoft.com")
                .defaultHeader("Ocp-Apim-Subscription-Key", key)
                .requestFactory(requestFactory)
                .build();
        log.info("Polish speech: Azure AI Speech, voice {}, region {}", voice, region);
        return new AzureSpeechSynthesizer(client, voice);
    }
}

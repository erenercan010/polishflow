package com.polishflow.config;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.polishflow.ai.ClaudeExplanationGenerator;
import com.polishflow.ai.DisabledExplanationGenerator;
import com.polishflow.ai.ExplanationGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * AI is optional. Without ANTHROPIC_API_KEY the app starts normally and the
 * AI endpoints answer "disabled"; the key is only ever read on the server.
 */
@Configuration
public class AiConfig {

    private static final Logger log = LoggerFactory.getLogger(AiConfig.class);

    @Bean
    public ExplanationGenerator explanationGenerator(@Value("${app.ai.api-key:}") String apiKey,
                                                     @Value("${app.ai.model}") String model) {
        if (apiKey.isBlank()) {
            log.info("ANTHROPIC_API_KEY is not set: AI explanations are switched off");
            return new DisabledExplanationGenerator();
        }
        AnthropicClient client = AnthropicOkHttpClient.builder()
                .apiKey(apiKey)
                // A learner is waiting on the other end, so give up rather than hang.
                .timeout(Duration.ofSeconds(60))
                .maxRetries(1)
                .build();
        log.info("AI explanations are switched on (model {})", model);
        return new ClaudeExplanationGenerator(client, model);
    }
}

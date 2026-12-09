package com.polishflow.ai;

import com.anthropic.client.AnthropicClient;
import com.anthropic.core.JsonValue;
import com.anthropic.errors.AnthropicException;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.StopReason;
import com.anthropic.models.messages.StructuredMessage;
import com.anthropic.models.messages.StructuredMessageCreateParams;
import com.polishflow.entity.CatalogItem;
import com.polishflow.exception.AiUnavailableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Asks Claude for an explanation. The catalog item's own data goes into the
 * prompt, so the model builds on the checked translation instead of
 * inventing its own.
 */
public class ClaudeExplanationGenerator implements ExplanationGenerator {

    private static final Logger log = LoggerFactory.getLogger(ClaudeExplanationGenerator.class);

    static final String SYSTEM_PROMPT = """
            You help Turkish speakers learn Polish in a language-learning app. You will get one word \
            or expression from the app's course, with the translation the course teaches. Write a \
            short extra explanation for the learner, in Turkish:
            - grammarNote: what is useful to know about using it (for example gender, the case it \
            takes, aspect pairs, or when it sounds formal or casual). 2-4 sentences.
            - examples: three new, natural everyday sentences that use it, at the learner's level, \
            each with a Turkish translation. Do not repeat the course's own example.
            - memoryTip: one short tip that helps remember it.
            Keep the meaning the course gives; do not contradict its translation. If you are not \
            sure about a grammar detail, leave it out rather than guess.""";

    /** Lets Claude switch to another model when this one declines, instead of failing. */
    private static final String FALLBACK_BETA = "server-side-fallback-2026-07-01";

    private final AnthropicClient client;
    private final String model;

    public ClaudeExplanationGenerator(AnthropicClient client, String model) {
        this.client = client;
        this.model = model;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    @Override
    public String model() {
        return model;
    }

    @Override
    public AiExplanationContent generate(CatalogItem item) {
        StructuredMessageCreateParams<AiExplanationContent> params = MessageCreateParams.builder()
                .model(model)
                .maxTokens(16000L)
                .system(SYSTEM_PROMPT)
                .addUserMessage(describe(item))
                .outputConfig(AiExplanationContent.class)
                .putAdditionalHeader("anthropic-beta", FALLBACK_BETA)
                .putAdditionalBodyProperty("fallbacks", JsonValue.from("default"))
                .build();

        try {
            StructuredMessage<AiExplanationContent> response = client.messages().create(params);
            if (response.stopReason().filter(StopReason.REFUSAL::equals).isPresent()) {
                log.warn("Claude declined to explain catalog item {}", item.getCode());
                throw new AiUnavailableException();
            }
            // Reading the text parses the JSON answer, which can fail too: keep it inside the try.
            return response.content().stream()
                    .flatMap(block -> block.text().stream())
                    .map(text -> text.text())
                    .findFirst()
                    .orElseThrow(AiUnavailableException::new);
        } catch (AnthropicException e) {
            // Only the error class and message are logged, never the API key.
            log.warn("Claude request failed: {}: {}", e.getClass().getSimpleName(), e.getMessage());
            throw new AiUnavailableException();
        }
    }

    /** The item as the model sees it: everything the course already says about it. */
    static String describe(CatalogItem item) {
        StringBuilder text = new StringBuilder()
                .append("Learner level: ").append(item.getLesson().getCefrLevel()).append('\n')
                .append("Topic: ").append(item.getLesson().getTopic().getNameTr()).append('\n')
                .append("Type: ").append(item.getItemType()).append('\n')
                .append("Polish: ").append(item.getPolishText()).append('\n')
                .append("Turkish (taught by the course): ").append(item.getTurkishTranslation()).append('\n');
        if (item.getPartOfSpeech() != null) {
            text.append("Part of speech: ").append(item.getPartOfSpeech()).append('\n');
        }
        if (item.getExampleSentence() != null) {
            text.append("Course example: ").append(item.getExampleSentence())
                    .append(" (").append(item.getExampleTranslation()).append(")\n");
        }
        if (item.getUsageNote() != null) {
            text.append("Course usage note: ").append(item.getUsageNote()).append('\n');
        }
        return text.toString();
    }
}

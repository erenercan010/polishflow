package com.polishflow.ai;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.polishflow.entity.CatalogItem;
import com.polishflow.entity.CefrLevel;
import com.polishflow.entity.ItemType;
import com.polishflow.entity.Lesson;
import com.polishflow.entity.PartOfSpeech;
import com.polishflow.entity.Topic;
import com.polishflow.exception.AiUnavailableException;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ClaudeExplanationGeneratorTest {

    @Test
    void thePromptCarriesWhatTheCourseAlreadyTeaches() {
        String prompt = ClaudeExplanationGenerator.describe(bread());

        assertThat(prompt)
                .contains("Learner level: A1", "Polish: chleb", "Turkish (taught by the course): ekmek",
                        "Part of speech: NOUN", "Course example: Poproszę chleb. (Ekmek alabilir miyim?)")
                .doesNotContain("usage note");
    }

    private static CatalogItem bread() {
        Topic topic = new Topic("SHOPPING");
        topic.setNameTr("Alışveriş");
        Lesson lesson = new Lesson("a1-02");
        lesson.setCefrLevel(CefrLevel.A1);
        lesson.setTopic(topic);
        CatalogItem bread = new CatalogItem("a1-shopping-chleb");
        bread.setLesson(lesson);
        bread.setItemType(ItemType.WORD);
        bread.setPartOfSpeech(PartOfSpeech.NOUN);
        bread.setPolishText("chleb");
        bread.setTurkishTranslation("ekmek");
        bread.setExampleSentence("Poproszę chleb.");
        bread.setExampleTranslation("Ekmek alabilir miyim?");
        return bread;
    }

    /**
     * Builds a real request (which also derives the JSON schema) and sends it
     * to a port where nothing listens: the failure must become "unavailable",
     * not crash the request. No real API is contacted.
     */
    @Test
    void anUnreachableServiceBecomesUnavailable() {
        AnthropicClient client = AnthropicOkHttpClient.builder()
                .apiKey("test-key-not-real")
                .baseUrl("http://127.0.0.1:9")
                .maxRetries(0)
                .timeout(Duration.ofSeconds(2))
                .build();
        ClaudeExplanationGenerator generator = new ClaudeExplanationGenerator(client, "claude-opus-5-5");

        assertThatThrownBy(() -> generator.generate(bread())).isInstanceOf(AiUnavailableException.class);
    }

    @Test
    void withoutAKeyTheGeneratorIsSwitchedOff() {
        assertThat(new DisabledExplanationGenerator().isEnabled()).isFalse();
    }
}

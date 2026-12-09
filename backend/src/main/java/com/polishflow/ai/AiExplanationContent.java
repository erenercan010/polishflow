package com.polishflow.ai;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import java.util.List;

/**
 * What the model must return. The Claude SDK turns this record into a JSON
 * schema (structured outputs), so the answer always has exactly these fields.
 * The descriptions are part of that schema and guide the model.
 */
public record AiExplanationContent(
        @JsonPropertyDescription("Short grammar or usage explanation in Turkish, 2-4 sentences")
        String grammarNote,
        @JsonPropertyDescription("Exactly 3 new example sentences using the item, each with a Turkish translation")
        List<Example> examples,
        @JsonPropertyDescription("One short memory tip in Turkish")
        String memoryTip) {

    public record Example(
            @JsonPropertyDescription("Natural Polish sentence")
            String polish,
            @JsonPropertyDescription("Turkish translation of the sentence")
            String turkish) {
    }
}

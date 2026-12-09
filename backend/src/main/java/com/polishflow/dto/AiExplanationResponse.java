package com.polishflow.dto;

import com.polishflow.ai.AiExplanationContent;

import java.time.Instant;
import java.util.List;

/** An AI explanation. {@code model} lets the page say clearly which AI wrote it. */
public record AiExplanationResponse(
        String grammarNote,
        List<AiExplanationContent.Example> examples,
        String memoryTip,
        String model,
        Instant generatedAt) {

    public static AiExplanationResponse of(AiExplanationContent content, String model, Instant generatedAt) {
        return new AiExplanationResponse(content.grammarNote(), content.examples(), content.memoryTip(), model,
                generatedAt);
    }
}

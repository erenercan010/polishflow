package com.polishflow.dto;

import com.polishflow.entity.Difficulty;
import com.polishflow.entity.Vocabulary;
import com.polishflow.entity.WordCategory;

import java.time.Instant;

public record VocabularyResponse(
        Long id,
        String polishWord,
        String turkishTranslation,
        String englishTranslation,
        String exampleSentence,
        String exampleTranslation,
        WordCategory category,
        Difficulty difficulty,
        String notes,
        Instant createdAt,
        Instant updatedAt) {

    public static VocabularyResponse from(Vocabulary v) {
        return new VocabularyResponse(v.getId(), v.getPolishWord(), v.getTurkishTranslation(),
                v.getEnglishTranslation(), v.getExampleSentence(), v.getExampleTranslation(),
                v.getCategory(), v.getDifficulty(), v.getNotes(), v.getCreatedAt(), v.getUpdatedAt());
    }
}

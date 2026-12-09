package com.polishflow.dto;

import com.polishflow.entity.Difficulty;
import com.polishflow.entity.WordCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Body of both "create word" and "update word"; the limits match the column sizes. */
public record VocabularyRequest(
        @NotBlank(message = "Polish word is required")
        @Size(max = 100, message = "Polish word must be at most 100 characters")
        String polishWord,

        @NotBlank(message = "Turkish translation is required")
        @Size(max = 200, message = "Turkish translation must be at most 200 characters")
        String turkishTranslation,

        @Size(max = 200, message = "English translation must be at most 200 characters")
        String englishTranslation,

        @Size(max = 500, message = "Example sentence must be at most 500 characters")
        String exampleSentence,

        @Size(max = 500, message = "Example translation must be at most 500 characters")
        String exampleTranslation,

        @NotNull(message = "Category is required")
        WordCategory category,

        @NotNull(message = "Difficulty is required")
        Difficulty difficulty,

        @Size(max = 1000, message = "Notes must be at most 1000 characters")
        String notes) {
}

package com.polishflow.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record QuizResultRequest(
        @Min(1) @Max(50) int totalQuestions,
        @Min(0) int correctAnswers,
        @Min(0) @Max(86_400) int durationSeconds) {

    /** Bean Validation calls this like a field check; it appears as field "consistent". */
    @AssertTrue(message = "correctAnswers cannot be more than totalQuestions")
    public boolean isConsistent() {
        return correctAnswers <= totalQuestions;
    }
}

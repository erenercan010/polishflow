package com.polishflow.dto;

import com.polishflow.entity.QuizResult;

import java.time.Instant;

public record QuizResultResponse(Long id, int totalQuestions, int correctAnswers, int scorePercentage,
                                 int durationSeconds, Instant completedAt) {

    public static QuizResultResponse from(QuizResult result) {
        return new QuizResultResponse(result.getId(), result.getTotalQuestions(), result.getCorrectAnswers(),
                result.getScorePercentage(), result.getDurationSeconds(), result.getCompletedAt());
    }
}

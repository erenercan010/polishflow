package com.polishflow.dto;

import com.polishflow.entity.LearningStatus;

import java.time.LocalDate;

/** The outcome of one answer: when the card comes back, and how many are still due. */
public record ReviewResultResponse(LearningStatus status, int intervalDays, LocalDate nextReviewDate,
                                   long remainingDue) {
}

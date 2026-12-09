package com.polishflow.dto;

import com.polishflow.entity.DailyGoal;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record GoalRequest(
        @Min(value = DailyGoal.MIN_REVIEWS_GOAL, message = "Goal must be at least 5")
        @Max(value = DailyGoal.MAX_REVIEWS_GOAL, message = "Goal must be at most 200")
        int dailyReviewsGoal) {
}

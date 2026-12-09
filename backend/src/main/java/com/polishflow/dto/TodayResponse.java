package com.polishflow.dto;

import com.polishflow.entity.CefrLevel;

import java.time.LocalDate;

/**
 * Everything the "Today" page shows in one response.
 *
 * @param lesson null when the user has finished every lesson of their level
 */
public record TodayResponse(
        LocalDate date,
        CefrLevel cefrLevel,
        DailyLessonResponse lesson,
        int completedLessonsInLevel,
        int totalLessonsInLevel,
        long reviewsDue,
        int reviewsToday,
        int dailyReviewsGoal,
        int currentStreak) {
}

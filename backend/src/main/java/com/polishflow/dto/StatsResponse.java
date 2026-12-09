package com.polishflow.dto;

import com.polishflow.entity.CefrLevel;

import java.time.LocalDate;
import java.util.List;

/**
 * The statistics page in one response. Every number is computed from what
 * the user actually did (review_progress, user_lessons, daily_activity,
 * quiz_results); nothing is stored twice.
 *
 * @param learning     items met but not yet remembered (status NEW or LEARNING)
 * @param quizAccuracy percentage of correct quiz answers, null before the first quiz
 */
public record StatsResponse(
        long wordsEncountered,
        long learning,
        long reviewing,
        long mastered,
        long dueToday,
        long lessonsCompleted,
        int currentStreak,
        int longestStreak,
        long quizzesTaken,
        Integer quizAccuracy,
        List<DayActivity> lastSevenDays,
        List<LevelProgress> levels) {

    public record DayActivity(LocalDate date, int lessonsCompleted, int wordsReviewed, int quizzesCompleted) {
    }

    public record LevelProgress(CefrLevel level, long completedLessons, long totalLessons) {
    }
}

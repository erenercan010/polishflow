package com.polishflow.service;

import com.polishflow.entity.LearningStatus;
import com.polishflow.entity.ReviewRating;

import java.time.LocalDate;

/**
 * The SM-2 spaced repetition algorithm (Piotr Woźniak, SuperMemo 2, 1987).
 * <p>
 * Idea: review a word just before you would forget it. Every correct answer
 * makes the next gap longer, and how much longer depends on how easy the word
 * is for this learner (the "easiness factor").
 * <ol>
 *   <li>Correct (quality 3-5): the gap becomes 1 day, then 6 days, then the
 *       previous gap multiplied by the easiness factor.</li>
 *   <li>Wrong (quality 0-2): start again with a 1-day gap.</li>
 *   <li>Every answer adjusts the easiness factor: up for easy answers, down
 *       for hard ones, never below 1.3.</li>
 * </ol>
 * This class only calculates. It has no database access and no clock, so
 * every rule can be checked with plain unit tests.
 */
public final class Sm2Scheduler {

    public static final double MIN_EASINESS_FACTOR = 1.3;
    /** A word whose gap reaches three weeks counts as mastered. */
    public static final int MASTERED_INTERVAL_DAYS = 21;

    private Sm2Scheduler() {
    }

    /** The state of one card before or after a review. */
    public record State(int repetitionCount, double easinessFactor, int intervalDays) {
    }

    /** What a review produces: the new state, the next date and the status. */
    public record Result(State state, LocalDate nextReviewDate, LearningStatus status) {
    }

    public static Result review(State current, ReviewRating rating, LocalDate today) {
        int quality = rating.quality();

        int repetitions;
        int interval;
        if (quality >= 3) {
            interval = switch (current.repetitionCount()) {
                case 0 -> 1;
                case 1 -> 6;
                default -> (int) Math.round(current.intervalDays() * current.easinessFactor());
            };
            repetitions = current.repetitionCount() + 1;
        } else {
            repetitions = 0;
            interval = 1;
        }

        // The SM-2 formula. For quality 5 it adds 0.1, for 4 it leaves the
        // factor as it is, and lower answers take more and more away.
        int miss = 5 - quality;
        double easiness = current.easinessFactor() + (0.1 - miss * (0.08 + miss * 0.02));
        easiness = Math.max(MIN_EASINESS_FACTOR, easiness);

        State next = new State(repetitions, easiness, interval);
        return new Result(next, today.plusDays(interval), statusOf(next));
    }

    static LearningStatus statusOf(State state) {
        if (state.repetitionCount() == 0) {
            return LearningStatus.LEARNING;
        }
        return state.intervalDays() >= MASTERED_INTERVAL_DAYS ? LearningStatus.MASTERED : LearningStatus.REVIEW;
    }
}

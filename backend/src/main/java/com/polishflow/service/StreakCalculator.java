package com.polishflow.service;

import java.time.LocalDate;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/** Pure date arithmetic for streaks, kept apart so it is easy to unit test. */
public final class StreakCalculator {

    private StreakCalculator() {
    }

    /**
     * Number of days in a row, up to today, on which the user studied.
     * <p>
     * A day that has not been studied YET does not break the streak: until
     * midnight the user can still keep it alive, so if today is missing the
     * count starts from yesterday.
     */
    public static int currentStreak(Collection<LocalDate> activeDays, LocalDate today) {
        Set<LocalDate> days = new HashSet<>(activeDays);
        LocalDate day = days.contains(today) ? today : today.minusDays(1);

        int streak = 0;
        while (days.contains(day)) {
            streak++;
            day = day.minusDays(1);
        }
        return streak;
    }

    /** The longest run of consecutive study days ever. */
    public static int longestStreak(Collection<LocalDate> activeDays) {
        Set<LocalDate> days = new HashSet<>(activeDays);
        int longest = 0;
        for (LocalDate day : days) {
            // Only count from the first day of a run, so each run is walked once.
            if (days.contains(day.minusDays(1))) {
                continue;
            }
            int length = 0;
            while (days.contains(day.plusDays(length))) {
                length++;
            }
            longest = Math.max(longest, length);
        }
        return longest;
    }
}

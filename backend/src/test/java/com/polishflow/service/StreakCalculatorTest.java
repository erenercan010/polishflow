package com.polishflow.service;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class StreakCalculatorTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 9);

    @Test
    void noActivityIsNoStreak() {
        assertThat(StreakCalculator.currentStreak(List.of(), TODAY)).isZero();
    }

    @Test
    void countsConsecutiveDaysEndingToday() {
        assertThat(StreakCalculator.currentStreak(days(0, 1, 2), TODAY)).isEqualTo(3);
    }

    @Test
    void todayNotStudiedYetDoesNotBreakTheStreak() {
        assertThat(StreakCalculator.currentStreak(days(1, 2), TODAY)).isEqualTo(2);
    }

    @Test
    void aMissedDayEndsTheStreak() {
        // Studied today and three days ago, but not in between.
        assertThat(StreakCalculator.currentStreak(days(0, 3, 4), TODAY)).isEqualTo(1);
        // Last studied the day before yesterday: the streak is gone.
        assertThat(StreakCalculator.currentStreak(days(2, 3), TODAY)).isZero();
    }

    private static List<LocalDate> days(int... daysAgo) {
        return java.util.Arrays.stream(daysAgo).mapToObj(TODAY::minusDays).toList();
    }

    @Test
    void longestStreakFindsTheLongestRunAnywhereInHistory() {
        LocalDate d = LocalDate.of(2026, 11, 1);
        List<LocalDate> days = List.of(d, d.plusDays(1), d.plusDays(5), d.plusDays(6), d.plusDays(7), d.plusDays(20));

        assertThat(StreakCalculator.longestStreak(days)).isEqualTo(3);
        assertThat(StreakCalculator.longestStreak(List.of())).isZero();
    }
}

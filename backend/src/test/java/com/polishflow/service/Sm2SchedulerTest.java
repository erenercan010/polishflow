package com.polishflow.service;

import com.polishflow.entity.LearningStatus;
import com.polishflow.entity.ReviewRating;
import com.polishflow.service.Sm2Scheduler.Result;
import com.polishflow.service.Sm2Scheduler.State;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class Sm2SchedulerTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 9);
    private static final State NEW_CARD = new State(0, 2.5, 0);

    @Test
    void firstCorrectAnswerComesBackTomorrow() {
        Result result = Sm2Scheduler.review(NEW_CARD, ReviewRating.GOOD, TODAY);

        assertThat(result.state().repetitionCount()).isEqualTo(1);
        assertThat(result.state().intervalDays()).isEqualTo(1);
        assertThat(result.nextReviewDate()).isEqualTo(TODAY.plusDays(1));
        assertThat(result.status()).isEqualTo(LearningStatus.REVIEW);
    }

    @Test
    void secondCorrectAnswerComesBackInSixDays() {
        Result result = Sm2Scheduler.review(new State(1, 2.5, 1), ReviewRating.GOOD, TODAY);

        assertThat(result.state().intervalDays()).isEqualTo(6);
        assertThat(result.nextReviewDate()).isEqualTo(TODAY.plusDays(6));
    }

    @Test
    void laterGapsAreMultipliedByTheEasinessFactor() {
        Result result = Sm2Scheduler.review(new State(2, 2.5, 6), ReviewRating.GOOD, TODAY);

        // 6 days x 2.5 = 15 days
        assertThat(result.state().intervalDays()).isEqualTo(15);
        assertThat(result.state().repetitionCount()).isEqualTo(3);
    }

    @Test
    void aWrongAnswerStartsTheCardAgain() {
        Result result = Sm2Scheduler.review(new State(4, 2.5, 40), ReviewRating.AGAIN, TODAY);

        assertThat(result.state().repetitionCount()).isZero();
        assertThat(result.state().intervalDays()).isEqualTo(1);
        assertThat(result.status()).isEqualTo(LearningStatus.LEARNING);
    }

    @Test
    void easinessFactorFollowsTheSm2Formula() {
        assertThat(Sm2Scheduler.review(NEW_CARD, ReviewRating.EASY, TODAY).state().easinessFactor())
                .isCloseTo(2.6, within(1e-9));
        assertThat(Sm2Scheduler.review(NEW_CARD, ReviewRating.GOOD, TODAY).state().easinessFactor())
                .isCloseTo(2.5, within(1e-9));
        assertThat(Sm2Scheduler.review(NEW_CARD, ReviewRating.HARD, TODAY).state().easinessFactor())
                .isCloseTo(2.36, within(1e-9));
        assertThat(Sm2Scheduler.review(NEW_CARD, ReviewRating.AGAIN, TODAY).state().easinessFactor())
                .isCloseTo(1.96, within(1e-9));
    }

    @ParameterizedTest
    @EnumSource(ReviewRating.class)
    void easinessFactorNeverDropsBelowTheMinimum(ReviewRating rating) {
        State hardestCard = new State(3, Sm2Scheduler.MIN_EASINESS_FACTOR, 10);

        assertThat(Sm2Scheduler.review(hardestCard, rating, TODAY).state().easinessFactor())
                .isGreaterThanOrEqualTo(Sm2Scheduler.MIN_EASINESS_FACTOR);
    }

    @Test
    void aGapOfThreeWeeksOrMoreMeansMastered() {
        Result result = Sm2Scheduler.review(new State(3, 2.5, 15), ReviewRating.GOOD, TODAY);

        // 15 x 2.5 = 37.5, rounded to 38 days
        assertThat(result.state().intervalDays()).isEqualTo(38);
        assertThat(result.status()).isEqualTo(LearningStatus.MASTERED);
    }

    @Test
    void aWordKnownEveryTimeIsSeenLessAndLessOften() {
        State state = NEW_CARD;
        int previousGap = 0;
        for (int review = 0; review < 6; review++) {
            state = Sm2Scheduler.review(state, ReviewRating.GOOD, TODAY).state();
            assertThat(state.intervalDays()).isGreaterThan(previousGap);
            previousGap = state.intervalDays();
        }
        // 1, 6, 15, 38, 95, 238 days
        assertThat(previousGap).isEqualTo(238);
    }
}

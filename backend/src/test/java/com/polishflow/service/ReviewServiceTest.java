package com.polishflow.service;

import com.polishflow.dto.ReviewResultResponse;
import com.polishflow.entity.CatalogItem;
import com.polishflow.entity.DailyActivity;
import com.polishflow.entity.LearningStatus;
import com.polishflow.entity.ReviewProgress;
import com.polishflow.entity.ReviewRating;
import com.polishflow.entity.User;
import com.polishflow.exception.ResourceNotFoundException;
import com.polishflow.exception.ReviewNotDueException;
import com.polishflow.repository.DailyActivityRepository;
import com.polishflow.repository.ReviewProgressRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-09T09:00:00Z");
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 9);

    @Mock
    private ReviewProgressRepository reviewProgressRepository;
    @Mock
    private DailyActivityRepository dailyActivityRepository;

    private ReviewService service;
    private User user;

    @BeforeEach
    void setUp() {
        service = new ReviewService(reviewProgressRepository, dailyActivityRepository,
                Clock.fixed(NOW, ZoneId.of("Europe/Warsaw")));
        user = new User("eren", "eren@example.com", "hash");
    }

    @Test
    void aDueCardIsRescheduledWithSm2AndTheDayIsRecorded() {
        ReviewProgress card = new ReviewProgress(user, new CatalogItem("a1-chleb"), TODAY);
        when(reviewProgressRepository.findForUpdate(7L, 11L)).thenReturn(Optional.of(card));
        when(reviewProgressRepository.countByUserIdAndNextReviewDateLessThanEqual(7L, TODAY)).thenReturn(3L);

        ReviewResultResponse result = service.review(7L, 11L, ReviewRating.GOOD);

        assertThat(card.getRepetitionCount()).isEqualTo(1);
        assertThat(card.getIntervalDays()).isEqualTo(1);
        assertThat(card.getNextReviewDate()).isEqualTo(TODAY.plusDays(1));
        assertThat(card.getStatus()).isEqualTo(LearningStatus.REVIEW);
        assertThat(card.getLastReviewedAt()).isEqualTo(NOW);
        assertThat(result.remainingDue()).isEqualTo(3);

        ArgumentCaptor<DailyActivity> activity = ArgumentCaptor.forClass(DailyActivity.class);
        verify(dailyActivityRepository).save(activity.capture());
        assertThat(activity.getValue().getWordsReviewed()).isEqualTo(1);
    }

    @Test
    void anOverdueCardCanStillBeReviewed() {
        ReviewProgress card = new ReviewProgress(user, new CatalogItem("a1-chleb"), TODAY.minusDays(5));
        when(reviewProgressRepository.findForUpdate(7L, 11L)).thenReturn(Optional.of(card));

        service.review(7L, 11L, ReviewRating.AGAIN);

        assertThat(card.getStatus()).isEqualTo(LearningStatus.LEARNING);
        assertThat(card.getNextReviewDate()).isEqualTo(TODAY.plusDays(1));
    }

    @Test
    void aCardThatIsNotDueCannotBeAnswered() {
        ReviewProgress card = new ReviewProgress(user, new CatalogItem("a1-chleb"), TODAY.plusDays(1));
        when(reviewProgressRepository.findForUpdate(7L, 11L)).thenReturn(Optional.of(card));

        assertThatThrownBy(() -> service.review(7L, 11L, ReviewRating.EASY))
                .isInstanceOf(ReviewNotDueException.class);
        verify(dailyActivityRepository, never()).save(any());
    }

    @Test
    void aCardTheUserHasNeverMetIsNotFound() {
        when(reviewProgressRepository.findForUpdate(7L, 99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.review(7L, 99L, ReviewRating.GOOD))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void sessionSizeIsKeptInRange() {
        when(reviewProgressRepository.findDue(eq(7L), eq(TODAY), any())).thenReturn(List.of());

        service.dueCards(7L, 1000);

        ArgumentCaptor<Pageable> page = ArgumentCaptor.forClass(Pageable.class);
        verify(reviewProgressRepository).findDue(eq(7L), eq(TODAY), page.capture());
        assertThat(page.getValue().getPageSize()).isEqualTo(ReviewService.MAX_SESSION_SIZE);
    }
}

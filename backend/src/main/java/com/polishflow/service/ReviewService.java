package com.polishflow.service;

import com.polishflow.dto.ReviewCardResponse;
import com.polishflow.dto.ReviewResultResponse;
import com.polishflow.entity.DailyActivity;
import com.polishflow.entity.ReviewProgress;
import com.polishflow.entity.ReviewRating;
import com.polishflow.exception.ResourceNotFoundException;
import com.polishflow.exception.ReviewNotDueException;
import com.polishflow.repository.DailyActivityRepository;
import com.polishflow.repository.ReviewProgressRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/**
 * Review sessions: which cards are due, and what happens when one is answered.
 * The scheduling maths is in {@link Sm2Scheduler}; this class loads and saves.
 */
@Service
public class ReviewService {

    static final int MAX_SESSION_SIZE = 50;

    private final ReviewProgressRepository reviewProgressRepository;
    private final DailyActivityRepository dailyActivityRepository;
    private final Clock clock;

    public ReviewService(ReviewProgressRepository reviewProgressRepository,
                         DailyActivityRepository dailyActivityRepository, Clock clock) {
        this.reviewProgressRepository = reviewProgressRepository;
        this.dailyActivityRepository = dailyActivityRepository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<ReviewCardResponse> dueCards(Long userId, int limit) {
        LocalDate today = LocalDate.now(clock);
        return reviewProgressRepository
                .findDue(userId, today, PageRequest.of(0, Math.clamp(limit, 1, MAX_SESSION_SIZE)))
                .stream()
                .map(ReviewCardResponse::from)
                .toList();
    }

    /**
     * Applies one answer. Only a card that is due can be answered; this keeps
     * a double-clicked button from counting twice and pushing the card too far.
     */
    @Transactional
    public ReviewResultResponse review(Long userId, Long catalogItemId, ReviewRating rating) {
        LocalDate today = LocalDate.now(clock);
        // Looking the card up by user AND item: someone else's card is "not found".
        ReviewProgress progress = reviewProgressRepository.findForUpdate(userId, catalogItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found"));
        if (progress.getNextReviewDate().isAfter(today)) {
            throw new ReviewNotDueException();
        }

        Sm2Scheduler.Result result = Sm2Scheduler.review(
                new Sm2Scheduler.State(progress.getRepetitionCount(), progress.getEasinessFactor(),
                        progress.getIntervalDays()),
                rating, today);

        progress.setRepetitionCount(result.state().repetitionCount());
        progress.setEasinessFactor(result.state().easinessFactor());
        progress.setIntervalDays(result.state().intervalDays());
        progress.setNextReviewDate(result.nextReviewDate());
        progress.setStatus(result.status());
        progress.setLastReviewedAt(Instant.now(clock));

        DailyActivity activity = dailyActivityRepository.findByUserIdAndActivityDate(userId, today)
                .orElseGet(() -> new DailyActivity(progress.getUser(), today));
        activity.setWordsReviewed(activity.getWordsReviewed() + 1);
        dailyActivityRepository.save(activity);

        return new ReviewResultResponse(result.status(), result.state().intervalDays(), result.nextReviewDate(),
                reviewProgressRepository.countByUserIdAndNextReviewDateLessThanEqual(userId, today));
    }
}

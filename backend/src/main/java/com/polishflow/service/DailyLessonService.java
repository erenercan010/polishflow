package com.polishflow.service;

import com.polishflow.dto.CatalogItemResponse;
import com.polishflow.dto.DailyLessonResponse;
import com.polishflow.dto.TodayResponse;
import com.polishflow.entity.CatalogItem;
import com.polishflow.entity.CefrLevel;
import com.polishflow.entity.DailyActivity;
import com.polishflow.entity.ItemType;
import com.polishflow.entity.Lesson;
import com.polishflow.entity.ReviewProgress;
import com.polishflow.entity.User;
import com.polishflow.entity.UserLesson;
import com.polishflow.exception.LevelNotSelectedException;
import com.polishflow.exception.ResourceNotFoundException;
import com.polishflow.repository.CatalogItemRepository;
import com.polishflow.repository.DailyActivityRepository;
import com.polishflow.repository.LessonRepository;
import com.polishflow.repository.ReviewProgressRepository;
import com.polishflow.repository.UserLessonRepository;
import com.polishflow.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Hands out one lesson per user per day and records when it is finished.
 * <p>
 * The rule is simple: <b>today's lesson is the first lesson of the user's
 * level that they have not completed.</b> It is stored in user_lessons with
 * today's date, so the page shows the same lesson however often it is opened.
 * <ul>
 *   <li>Skipped a few days? The unfinished lesson simply becomes today's
 *       lesson again; nothing is skipped.</li>
 *   <li>Changed level before finishing today's lesson? It is replaced by a
 *       lesson of the new level. A finished lesson is never replaced.</li>
 *   <li>Finished every lesson of the level? There is no lesson until more
 *       content is added or the user moves up a level.</li>
 * </ul>
 */
@Service
public class DailyLessonService {

    /** How far back to look when counting the streak. */
    private static final int STREAK_LOOKBACK_DAYS = 400;

    private final UserRepository userRepository;
    private final LessonRepository lessonRepository;
    private final UserLessonRepository userLessonRepository;
    private final CatalogItemRepository catalogItemRepository;
    private final ReviewProgressRepository reviewProgressRepository;
    private final DailyActivityRepository dailyActivityRepository;
    private final GoalService goalService;
    private final Clock clock;

    public DailyLessonService(UserRepository userRepository, LessonRepository lessonRepository,
                              UserLessonRepository userLessonRepository,
                              CatalogItemRepository catalogItemRepository,
                              ReviewProgressRepository reviewProgressRepository,
                              DailyActivityRepository dailyActivityRepository, GoalService goalService,
                              Clock clock) {
        this.userRepository = userRepository;
        this.lessonRepository = lessonRepository;
        this.userLessonRepository = userLessonRepository;
        this.catalogItemRepository = catalogItemRepository;
        this.reviewProgressRepository = reviewProgressRepository;
        this.dailyActivityRepository = dailyActivityRepository;
        this.goalService = goalService;
        this.clock = clock;
    }

    /**
     * Returns today's lesson, assigning it first if this is the user's first
     * visit today. This writes to the database although it answers a GET, but
     * it is safe to repeat: the second call finds the row the first one made.
     */
    @Transactional
    public TodayResponse getToday(Long userId) {
        User user = lockUser(userId);
        LocalDate today = LocalDate.now(clock);
        return toResponse(user, today, assignToday(user, today));
    }

    /**
     * Marks today's lesson as finished. Every item of the lesson gets review
     * progress, with its first review tomorrow. Finishing twice changes nothing.
     */
    @Transactional
    public TodayResponse completeToday(Long userId) {
        User user = lockUser(userId);
        LocalDate today = LocalDate.now(clock);
        UserLesson userLesson = assignToday(user, today)
                .orElseThrow(() -> new ResourceNotFoundException("There is no lesson today"));

        if (!userLesson.isCompleted()) {
            userLesson.setCompletedAt(Instant.now(clock));

            int newItems = 0;
            for (CatalogItem item : catalogItemRepository.findByLessonInOrder(userLesson.getLesson().getId())) {
                // The check keeps this correct even if an item was met elsewhere before.
                if (!reviewProgressRepository.existsByUserIdAndCatalogItemId(user.getId(), item.getId())) {
                    reviewProgressRepository.save(new ReviewProgress(user, item, today.plusDays(1)));
                    newItems++;
                }
            }

            DailyActivity activity = dailyActivityRepository.findByUserIdAndActivityDate(user.getId(), today)
                    .orElseGet(() -> new DailyActivity(user, today));
            activity.setLessonsCompleted(activity.getLessonsCompleted() + 1);
            activity.setWordsLearned(activity.getWordsLearned() + newItems);
            dailyActivityRepository.save(activity);
        }
        return toResponse(user, today, Optional.of(userLesson));
    }

    /** Finds or creates today's assignment. Empty when the level has no lesson left. */
    private Optional<UserLesson> assignToday(User user, LocalDate today) {
        CefrLevel level = user.getCefrLevel();
        if (level == null) {
            throw new LevelNotSelectedException();
        }

        Optional<UserLesson> existing = userLessonRepository.findForDay(user.getId(), today);
        if (existing.isPresent()) {
            UserLesson todays = existing.get();
            if (todays.isCompleted() || todays.getLesson().getCefrLevel() == level) {
                return existing;
            }
            // Unfinished lesson of a level the user has just left: drop the assignment.
            userLessonRepository.delete(todays);
            // Run the DELETE now, before the INSERT below needs today's date again.
            userLessonRepository.flush();
        }

        List<Lesson> next = lessonRepository.findNotCompleted(level, user.getId(), PageRequest.of(0, 1));
        if (next.isEmpty()) {
            return Optional.empty();
        }
        Lesson lesson = next.getFirst();

        // Given on an earlier day but never finished: it moves to today.
        UserLesson assignment = userLessonRepository.findByUserIdAndLessonId(user.getId(), lesson.getId())
                .orElseGet(() -> new UserLesson(user, lesson, today));
        assignment.setAssignedDate(today);
        return Optional.of(userLessonRepository.save(assignment));
    }

    private TodayResponse toResponse(User user, LocalDate today, Optional<UserLesson> userLesson) {
        CefrLevel level = user.getCefrLevel();
        DailyLessonResponse lesson = userLesson.map(this::toLessonResponse).orElse(null);
        List<LocalDate> activeDays =
                dailyActivityRepository.findActiveDays(user.getId(), today.minusDays(STREAK_LOOKBACK_DAYS));

        return new TodayResponse(
                today,
                level,
                lesson,
                (int) userLessonRepository.countCompleted(user.getId(), level),
                (int) lessonRepository.countByCefrLevel(level),
                reviewProgressRepository.countByUserIdAndNextReviewDateLessThanEqual(user.getId(), today),
                dailyActivityRepository.findByUserIdAndActivityDate(user.getId(), today)
                        .map(DailyActivity::getWordsReviewed).orElse(0),
                goalService.dailyReviewsGoal(user.getId()),
                StreakCalculator.currentStreak(activeDays, today));
    }

    private DailyLessonResponse toLessonResponse(UserLesson userLesson) {
        Lesson lesson = userLesson.getLesson();
        List<CatalogItemResponse> items = catalogItemRepository.findByLessonInOrder(lesson.getId()).stream()
                .map(CatalogItemResponse::from)
                .toList();

        return new DailyLessonResponse(
                lesson.getTitleTr(),
                lesson.getTopic().getNameTr(),
                lesson.getCefrLevel(),
                lesson.getSequenceNumber(),
                userLesson.getCompletedAt(),
                items.stream().filter(item -> item.type() == ItemType.WORD).toList(),
                items.stream().filter(item -> item.type() == ItemType.EXPRESSION).toList());
    }

    private User lockUser(Long userId) {
        return userRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}

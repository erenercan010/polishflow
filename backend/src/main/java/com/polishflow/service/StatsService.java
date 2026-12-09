package com.polishflow.service;

import com.polishflow.dto.LevelCount;
import com.polishflow.dto.QuizTotals;
import com.polishflow.dto.StatsResponse;
import com.polishflow.dto.StatsResponse.DayActivity;
import com.polishflow.dto.StatsResponse.LevelProgress;
import com.polishflow.dto.StatusCount;
import com.polishflow.entity.CefrLevel;
import com.polishflow.entity.DailyActivity;
import com.polishflow.entity.LearningStatus;
import com.polishflow.repository.DailyActivityRepository;
import com.polishflow.repository.LessonRepository;
import com.polishflow.repository.QuizResultRepository;
import com.polishflow.repository.ReviewProgressRepository;
import com.polishflow.repository.UserLessonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Builds the statistics page. Counting is done by the database (group by,
 * count, sum) so that only a handful of numbers travel to Java, however much
 * history a user has.
 */
@Service
public class StatsService {

    static final int CHART_DAYS = 7;
    /** Streaks are computed from activity since this date; earlier than any real data. */
    private static final LocalDate HISTORY_START = LocalDate.of(2020, 1, 1);

    private final ReviewProgressRepository reviewProgressRepository;
    private final UserLessonRepository userLessonRepository;
    private final LessonRepository lessonRepository;
    private final DailyActivityRepository dailyActivityRepository;
    private final QuizResultRepository quizResultRepository;
    private final Clock clock;

    public StatsService(ReviewProgressRepository reviewProgressRepository, UserLessonRepository userLessonRepository,
                        LessonRepository lessonRepository, DailyActivityRepository dailyActivityRepository,
                        QuizResultRepository quizResultRepository, Clock clock) {
        this.reviewProgressRepository = reviewProgressRepository;
        this.userLessonRepository = userLessonRepository;
        this.lessonRepository = lessonRepository;
        this.dailyActivityRepository = dailyActivityRepository;
        this.quizResultRepository = quizResultRepository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public StatsResponse getStats(Long userId) {
        LocalDate today = LocalDate.now(clock);

        Map<LearningStatus, Long> byStatus = new EnumMap<>(LearningStatus.class);
        for (StatusCount row : reviewProgressRepository.countByStatus(userId)) {
            byStatus.put(row.status(), row.count());
        }
        long learning = byStatus.getOrDefault(LearningStatus.NEW, 0L)
                + byStatus.getOrDefault(LearningStatus.LEARNING, 0L);
        long reviewing = byStatus.getOrDefault(LearningStatus.REVIEW, 0L);
        long mastered = byStatus.getOrDefault(LearningStatus.MASTERED, 0L);

        List<LevelProgress> levels = levelProgress(userId);
        long lessonsCompleted = levels.stream().mapToLong(LevelProgress::completedLessons).sum();

        List<LocalDate> activeDays = dailyActivityRepository.findActiveDays(userId, HISTORY_START);

        QuizTotals quizzes = quizResultRepository.totals(userId);
        Integer accuracy = quizzes.totalQuestions() == 0
                ? null
                : (int) Math.round(quizzes.correctAnswers() * 100.0 / quizzes.totalQuestions());

        return new StatsResponse(
                learning + reviewing + mastered,
                learning,
                reviewing,
                mastered,
                reviewProgressRepository.countByUserIdAndNextReviewDateLessThanEqual(userId, today),
                lessonsCompleted,
                StreakCalculator.currentStreak(activeDays, today),
                StreakCalculator.longestStreak(activeDays),
                quizzes.quizzes(),
                accuracy,
                lastDays(userId, today),
                levels);
    }

    /** The last seven days including today, with zeros for days without activity. */
    private List<DayActivity> lastDays(Long userId, LocalDate today) {
        LocalDate from = today.minusDays(CHART_DAYS - 1L);
        Map<LocalDate, DailyActivity> byDate = dailyActivityRepository
                .findByUserIdAndActivityDateBetweenOrderByActivityDateAsc(userId, from, today).stream()
                .collect(Collectors.toMap(DailyActivity::getActivityDate, Function.identity()));

        List<DayActivity> days = new ArrayList<>();
        for (LocalDate day = from; !day.isAfter(today); day = day.plusDays(1)) {
            DailyActivity activity = byDate.get(day);
            days.add(activity == null
                    ? new DayActivity(day, 0, 0, 0)
                    : new DayActivity(day, activity.getLessonsCompleted(), activity.getWordsReviewed(),
                    activity.getQuizzesCompleted()));
        }
        return days;
    }

    private List<LevelProgress> levelProgress(Long userId) {
        Map<CefrLevel, Long> total = toMap(lessonRepository.countPerLevel());
        Map<CefrLevel, Long> completed = toMap(userLessonRepository.countCompletedPerLevel(userId));

        List<LevelProgress> levels = new ArrayList<>();
        for (CefrLevel level : CefrLevel.values()) {
            levels.add(new LevelProgress(level, completed.getOrDefault(level, 0L), total.getOrDefault(level, 0L)));
        }
        return levels;
    }

    private static Map<CefrLevel, Long> toMap(List<LevelCount> rows) {
        return rows.stream().collect(Collectors.toMap(LevelCount::level, LevelCount::count));
    }
}

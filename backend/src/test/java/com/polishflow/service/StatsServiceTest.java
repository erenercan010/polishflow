package com.polishflow.service;

import com.polishflow.dto.LevelCount;
import com.polishflow.dto.QuizTotals;
import com.polishflow.dto.StatsResponse;
import com.polishflow.dto.StatusCount;
import com.polishflow.entity.CefrLevel;
import com.polishflow.entity.DailyActivity;
import com.polishflow.entity.LearningStatus;
import com.polishflow.entity.User;
import com.polishflow.repository.DailyActivityRepository;
import com.polishflow.repository.LessonRepository;
import com.polishflow.repository.QuizResultRepository;
import com.polishflow.repository.ReviewProgressRepository;
import com.polishflow.repository.UserLessonRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StatsServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 9);

    @Mock
    private ReviewProgressRepository reviewProgressRepository;
    @Mock
    private UserLessonRepository userLessonRepository;
    @Mock
    private LessonRepository lessonRepository;
    @Mock
    private DailyActivityRepository dailyActivityRepository;
    @Mock
    private QuizResultRepository quizResultRepository;

    private StatsService service;

    @BeforeEach
    void setUp() {
        service = new StatsService(reviewProgressRepository, userLessonRepository, lessonRepository,
                dailyActivityRepository, quizResultRepository,
                Clock.fixed(Instant.parse("2026-12-09T09:00:00Z"), ZoneId.of("Europe/Warsaw")));
    }

    @Test
    void aNewUserGetsZerosAndNoQuizAccuracy() {
        when(quizResultRepository.totals(7L)).thenReturn(new QuizTotals(0, 0, 0));

        StatsResponse stats = service.getStats(7L);

        assertThat(stats.wordsEncountered()).isZero();
        assertThat(stats.quizAccuracy()).isNull();
        assertThat(stats.lastSevenDays()).hasSize(7)
                .allSatisfy(day -> assertThat(day.wordsReviewed()).isZero());
        assertThat(stats.lastSevenDays().getLast().date()).isEqualTo(TODAY);
        assertThat(stats.levels()).extracting(StatsResponse.LevelProgress::level)
                .containsExactly(CefrLevel.values());
    }

    @Test
    void combinesCountsStreaksAndTheLastSevenDays() {
        when(reviewProgressRepository.countByStatus(7L)).thenReturn(List.of(
                new StatusCount(LearningStatus.NEW, 4), new StatusCount(LearningStatus.LEARNING, 2),
                new StatusCount(LearningStatus.REVIEW, 5), new StatusCount(LearningStatus.MASTERED, 1)));
        when(reviewProgressRepository.countByUserIdAndNextReviewDateLessThanEqual(7L, TODAY)).thenReturn(3L);
        when(lessonRepository.countPerLevel()).thenReturn(List.of(new LevelCount(CefrLevel.A1, 3)));
        when(userLessonRepository.countCompletedPerLevel(7L)).thenReturn(List.of(new LevelCount(CefrLevel.A1, 2)));
        when(dailyActivityRepository.findActiveDays(eq(7L), any())).thenReturn(
                List.of(TODAY.minusDays(1), TODAY, TODAY.minusDays(10), TODAY.minusDays(11), TODAY.minusDays(12)));
        DailyActivity yesterday = new DailyActivity(new User("eren", "e@example.com", "hash"), TODAY.minusDays(1));
        yesterday.setWordsReviewed(15);
        when(dailyActivityRepository.findByUserIdAndActivityDateBetweenOrderByActivityDateAsc(
                7L, TODAY.minusDays(6), TODAY)).thenReturn(List.of(yesterday));
        when(quizResultRepository.totals(7L)).thenReturn(new QuizTotals(2, 13, 20));

        StatsResponse stats = service.getStats(7L);

        assertThat(stats.wordsEncountered()).isEqualTo(12);
        assertThat(stats.learning()).isEqualTo(6);
        assertThat(stats.reviewing()).isEqualTo(5);
        assertThat(stats.mastered()).isEqualTo(1);
        assertThat(stats.dueToday()).isEqualTo(3);
        assertThat(stats.lessonsCompleted()).isEqualTo(2);
        assertThat(stats.currentStreak()).isEqualTo(2);
        assertThat(stats.longestStreak()).isEqualTo(3);
        assertThat(stats.quizAccuracy()).isEqualTo(65);
        assertThat(stats.lastSevenDays().get(5).wordsReviewed()).isEqualTo(15);
        assertThat(stats.levels().getFirst()).isEqualTo(new StatsResponse.LevelProgress(CefrLevel.A1, 2, 3));
    }
}

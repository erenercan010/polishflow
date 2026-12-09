package com.polishflow.service;

import com.polishflow.dto.TodayResponse;
import com.polishflow.entity.CatalogItem;
import com.polishflow.entity.CefrLevel;
import com.polishflow.entity.DailyActivity;
import com.polishflow.entity.ItemType;
import com.polishflow.entity.Lesson;
import com.polishflow.entity.PartOfSpeech;
import com.polishflow.entity.ReviewProgress;
import com.polishflow.entity.Topic;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DailyLessonServiceTest {

    private static final ZoneId WARSAW = ZoneId.of("Europe/Warsaw");
    private static final Instant NOW = Instant.parse("2026-12-09T09:00:00Z");
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 9);

    @Mock
    private UserRepository userRepository;
    @Mock
    private LessonRepository lessonRepository;
    @Mock
    private UserLessonRepository userLessonRepository;
    @Mock
    private CatalogItemRepository catalogItemRepository;
    @Mock
    private ReviewProgressRepository reviewProgressRepository;
    @Mock
    private DailyActivityRepository dailyActivityRepository;
    @Mock
    private GoalService goalService;

    private DailyLessonService service;
    private User user;

    @BeforeEach
    void setUp() {
        service = new DailyLessonService(userRepository, lessonRepository, userLessonRepository,
                catalogItemRepository, reviewProgressRepository, dailyActivityRepository, goalService,
                Clock.fixed(NOW, WARSAW));
        user = new User("eren", "eren@example.com", "hash");
        ReflectionTestUtils.setField(user, "id", 7L);
        user.setCefrLevel(CefrLevel.A1);
        when(userRepository.findByIdForUpdate(7L)).thenReturn(Optional.of(user));
    }

    @Test
    void aUserWithoutALevelGetsNoLesson() {
        user.setCefrLevel(null);

        assertThatThrownBy(() -> service.getToday(7L)).isInstanceOf(LevelNotSelectedException.class);
    }

    @Test
    void theSameLessonIsReturnedAgainOnTheSameDay() {
        UserLesson todays = new UserLesson(user, lesson(1L, CefrLevel.A1, 1), TODAY);
        when(userLessonRepository.findForDay(7L, TODAY)).thenReturn(Optional.of(todays));

        TodayResponse response = service.getToday(7L);

        assertThat(response.lesson().title()).isEqualTo("Lesson A1-1");
        verify(lessonRepository, never()).findNotCompleted(any(), anyLong(), any());
        verify(userLessonRepository, never()).save(any());
    }

    @Test
    void theFirstVisitOfTheDayAssignsTheNextLesson() {
        when(lessonRepository.findNotCompleted(eq(CefrLevel.A1), eq(7L), any()))
                .thenReturn(List.of(lesson(2L, CefrLevel.A1, 2)));
        returnWhatIsSaved();

        TodayResponse response = service.getToday(7L);

        ArgumentCaptor<UserLesson> saved = ArgumentCaptor.forClass(UserLesson.class);
        verify(userLessonRepository).save(saved.capture());
        assertThat(saved.getValue().getAssignedDate()).isEqualTo(TODAY);
        assertThat(saved.getValue().getLesson().getId()).isEqualTo(2L);
        assertThat(response.lesson().sequenceNumber()).isEqualTo(2);
        assertThat(response.lesson().completedAt()).isNull();
    }

    @Test
    void anUnfinishedLessonFromAnEarlierDayBecomesTodaysLesson() {
        Lesson lesson = lesson(2L, CefrLevel.A1, 2);
        UserLesson threeDaysAgo = new UserLesson(user, lesson, TODAY.minusDays(3));
        when(lessonRepository.findNotCompleted(eq(CefrLevel.A1), eq(7L), any())).thenReturn(List.of(lesson));
        when(userLessonRepository.findByUserIdAndLessonId(7L, 2L)).thenReturn(Optional.of(threeDaysAgo));
        returnWhatIsSaved();

        service.getToday(7L);

        assertThat(threeDaysAgo.getAssignedDate()).isEqualTo(TODAY);
        verify(userLessonRepository).save(threeDaysAgo);
    }

    @Test
    void changingLevelReplacesAnUnfinishedLessonOfTheOldLevel() {
        user.setCefrLevel(CefrLevel.B1);
        UserLesson oldLevel = new UserLesson(user, lesson(1L, CefrLevel.A1, 1), TODAY);
        when(userLessonRepository.findForDay(7L, TODAY)).thenReturn(Optional.of(oldLevel));
        when(lessonRepository.findNotCompleted(eq(CefrLevel.B1), eq(7L), any()))
                .thenReturn(List.of(lesson(9L, CefrLevel.B1, 1)));
        returnWhatIsSaved();

        TodayResponse response = service.getToday(7L);

        var order = inOrder(userLessonRepository);
        order.verify(userLessonRepository).delete(oldLevel);
        order.verify(userLessonRepository).flush();
        order.verify(userLessonRepository).save(any());
        assertThat(response.lesson().cefrLevel()).isEqualTo(CefrLevel.B1);
    }

    @Test
    void aFinishedLessonStaysTodaysLessonEvenAfterALevelChange() {
        user.setCefrLevel(CefrLevel.B1);
        UserLesson finished = new UserLesson(user, lesson(1L, CefrLevel.A1, 1), TODAY);
        finished.setCompletedAt(NOW);
        when(userLessonRepository.findForDay(7L, TODAY)).thenReturn(Optional.of(finished));

        TodayResponse response = service.getToday(7L);

        assertThat(response.lesson().cefrLevel()).isEqualTo(CefrLevel.A1);
        verify(userLessonRepository, never()).delete(any());
    }

    @Test
    void whenEveryLessonOfTheLevelIsDoneThereIsNoLesson() {
        when(lessonRepository.findNotCompleted(eq(CefrLevel.A1), eq(7L), any())).thenReturn(List.of());
        when(lessonRepository.countByCefrLevel(CefrLevel.A1)).thenReturn(3L);
        when(userLessonRepository.countCompleted(7L, CefrLevel.A1)).thenReturn(3L);

        TodayResponse response = service.getToday(7L);

        assertThat(response.lesson()).isNull();
        assertThat(response.completedLessonsInLevel()).isEqualTo(3);
        assertThat(response.totalLessonsInLevel()).isEqualTo(3);
    }

    @Test
    void completingTheLessonSchedulesItsItemsForTomorrowAndRecordsTheDay() {
        Lesson lesson = lesson(1L, CefrLevel.A1, 1);
        UserLesson todays = new UserLesson(user, lesson, TODAY);
        when(userLessonRepository.findForDay(7L, TODAY)).thenReturn(Optional.of(todays));
        CatalogItem bread = item(11L, lesson, "chleb");
        CatalogItem milk = item(12L, lesson, "mleko");
        when(catalogItemRepository.findByLessonInOrder(1L)).thenReturn(List.of(bread, milk));
        // "mleko" was already met before, so only "chleb" is new.
        when(reviewProgressRepository.existsByUserIdAndCatalogItemId(7L, 11L)).thenReturn(false);
        when(reviewProgressRepository.existsByUserIdAndCatalogItemId(7L, 12L)).thenReturn(true);

        TodayResponse response = service.completeToday(7L);

        assertThat(todays.getCompletedAt()).isEqualTo(NOW);
        assertThat(response.lesson().completedAt()).isEqualTo(NOW);

        ArgumentCaptor<ReviewProgress> progress = ArgumentCaptor.forClass(ReviewProgress.class);
        verify(reviewProgressRepository).save(progress.capture());
        assertThat(progress.getValue().getCatalogItem()).isSameAs(bread);
        assertThat(progress.getValue().getNextReviewDate()).isEqualTo(TODAY.plusDays(1));

        ArgumentCaptor<DailyActivity> activity = ArgumentCaptor.forClass(DailyActivity.class);
        verify(dailyActivityRepository).save(activity.capture());
        assertThat(activity.getValue().getActivityDate()).isEqualTo(TODAY);
        assertThat(activity.getValue().getLessonsCompleted()).isEqualTo(1);
        assertThat(activity.getValue().getWordsLearned()).isEqualTo(1);
    }

    @Test
    void completingTwiceChangesNothing() {
        UserLesson finished = new UserLesson(user, lesson(1L, CefrLevel.A1, 1), TODAY);
        finished.setCompletedAt(NOW.minusSeconds(60));
        when(userLessonRepository.findForDay(7L, TODAY)).thenReturn(Optional.of(finished));

        service.completeToday(7L);

        assertThat(finished.getCompletedAt()).isEqualTo(NOW.minusSeconds(60));
        verify(reviewProgressRepository, never()).save(any());
        verify(dailyActivityRepository, never()).save(any());
    }

    @Test
    void completingWithoutALessonIsNotFound() {
        when(lessonRepository.findNotCompleted(eq(CefrLevel.A1), eq(7L), any())).thenReturn(List.of());

        assertThatThrownBy(() -> service.completeToday(7L)).isInstanceOf(ResourceNotFoundException.class);
    }

    private void returnWhatIsSaved() {
        when(userLessonRepository.save(any())).thenAnswer(call -> call.getArgument(0));
    }

    private static Lesson lesson(Long id, CefrLevel level, int sequence) {
        Topic topic = new Topic("SHOPPING");
        topic.setNameTr("Alışveriş");
        Lesson lesson = new Lesson("lesson-" + id);
        ReflectionTestUtils.setField(lesson, "id", id);
        lesson.setCefrLevel(level);
        lesson.setSequenceNumber(sequence);
        lesson.setTopic(topic);
        lesson.setTitleTr("Lesson " + level + "-" + sequence);
        return lesson;
    }

    private static CatalogItem item(Long id, Lesson lesson, String polish) {
        CatalogItem item = new CatalogItem("item-" + id);
        ReflectionTestUtils.setField(item, "id", id);
        item.setLesson(lesson);
        item.setItemType(ItemType.WORD);
        item.setPartOfSpeech(PartOfSpeech.NOUN);
        item.setPolishText(polish);
        item.setTurkishTranslation("...");
        return item;
    }
}

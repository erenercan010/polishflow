package com.polishflow.service;

import com.polishflow.dto.QuizResultRequest;
import com.polishflow.entity.CatalogItem;
import com.polishflow.entity.DailyActivity;
import com.polishflow.entity.QuizResult;
import com.polishflow.entity.ReviewProgress;
import com.polishflow.entity.User;
import com.polishflow.exception.NotEnoughWordsException;
import com.polishflow.repository.CatalogItemRepository;
import com.polishflow.repository.DailyActivityRepository;
import com.polishflow.repository.QuizResultRepository;
import com.polishflow.repository.ReviewProgressRepository;
import com.polishflow.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuizServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 9);

    @Mock
    private ReviewProgressRepository reviewProgressRepository;
    @Mock
    private CatalogItemRepository catalogItemRepository;
    @Mock
    private QuizResultRepository quizResultRepository;
    @Mock
    private DailyActivityRepository dailyActivityRepository;
    @Mock
    private UserRepository userRepository;

    private QuizService service;
    private final User user = new User("eren", "eren@example.com", "hash");

    @BeforeEach
    void setUp() {
        service = new QuizService(reviewProgressRepository, catalogItemRepository, quizResultRepository,
                dailyActivityRepository, userRepository,
                Clock.fixed(Instant.parse("2026-12-09T09:00:00Z"), ZoneId.of("Europe/Warsaw")), new Random(1));
    }

    @Test
    void aQuizNeedsAtLeastFourLearnedWords() {
        List<ReviewProgress> three = List.of(progress("a"), progress("b"), progress("c"));
        when(reviewProgressRepository.findAllWithItems(7L)).thenReturn(three);

        assertThatThrownBy(() -> service.generate(7L, 10)).isInstanceOf(NotEnoughWordsException.class);
        verifyNoInteractions(catalogItemRepository);
    }

    @Test
    void savingAResultStoresItAndCountsTheQuizForToday() {
        when(userRepository.getReferenceById(7L)).thenReturn(user);
        when(quizResultRepository.save(any())).thenAnswer(call -> call.getArgument(0));
        DailyActivity today = new DailyActivity(user, TODAY);
        when(dailyActivityRepository.findByUserIdAndActivityDate(7L, TODAY)).thenReturn(Optional.of(today));

        var response = service.saveResult(7L, new QuizResultRequest(10, 7, 95));

        ArgumentCaptor<QuizResult> saved = ArgumentCaptor.forClass(QuizResult.class);
        verify(quizResultRepository).save(saved.capture());
        assertThat(saved.getValue().getCorrectAnswers()).isEqualTo(7);
        assertThat(response.scorePercentage()).isEqualTo(70);
        assertThat(today.getQuizzesCompleted()).isEqualTo(1);
    }

    private ReviewProgress progress(String code) {
        return new ReviewProgress(user, new CatalogItem(code), TODAY);
    }
}

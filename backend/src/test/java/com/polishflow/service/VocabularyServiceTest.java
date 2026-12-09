package com.polishflow.service;

import com.polishflow.dto.VocabularyRequest;
import com.polishflow.dto.VocabularyResponse;
import com.polishflow.dto.VocabularySort;
import com.polishflow.entity.Difficulty;
import com.polishflow.entity.LearningStatus;
import com.polishflow.entity.ReviewProgress;
import com.polishflow.entity.User;
import com.polishflow.entity.Vocabulary;
import com.polishflow.entity.WordCategory;
import com.polishflow.exception.DuplicateResourceException;
import com.polishflow.exception.ErrorCode;
import com.polishflow.exception.ResourceNotFoundException;
import com.polishflow.repository.ReviewProgressRepository;
import com.polishflow.repository.UserRepository;
import com.polishflow.repository.VocabularyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VocabularyServiceTest {

    private static final Long USER_ID = 7L;
    private static final Long OTHER_USER_ID = 8L;
    private static final Long WORD_ID = 100L;

    @Mock
    private VocabularyRepository vocabularyRepository;
    @Mock
    private ReviewProgressRepository reviewProgressRepository;
    @Mock
    private UserRepository userRepository;

    // A clock frozen at 23:30 UTC on 9 March, which is already 10 March in Warsaw.
    private final Clock clock = Clock.fixed(Instant.parse("2026-03-09T23:30:00Z"), ZoneId.of("Europe/Warsaw"));

    private VocabularyService service;
    private final User owner = new User("eren", "eren@example.com", "hash");

    @BeforeEach
    void setUp() {
        service = new VocabularyService(vocabularyRepository, reviewProgressRepository, userRepository, clock);
    }

    private static VocabularyRequest request(String polish, String turkish) {
        return new VocabularyRequest(polish, turkish, null, null, null,
                WordCategory.NOUN, Difficulty.EASY, null);
    }

    @Test
    void createSavesTheWordForTheLoggedInUser() {
        when(userRepository.getReferenceById(USER_ID)).thenReturn(owner);
        when(vocabularyRepository.save(any(Vocabulary.class))).thenAnswer(i -> i.getArgument(0));

        VocabularyResponse response = service.create(USER_ID, new VocabularyRequest(
                "  dom ", " ev ", "house", "To jest mój dom.", "Bu benim evim.",
                WordCategory.NOUN, Difficulty.EASY, "   "));

        ArgumentCaptor<Vocabulary> saved = ArgumentCaptor.forClass(Vocabulary.class);
        verify(vocabularyRepository).save(saved.capture());
        assertThat(saved.getValue().getUser()).isSameAs(owner);
        assertThat(response.polishWord()).isEqualTo("dom");          // trimmed
        assertThat(response.turkishTranslation()).isEqualTo("ev");
        assertThat(response.englishTranslation()).isEqualTo("house");
        assertThat(response.notes()).isNull();                        // blank becomes null
    }

    @Test
    void createSchedulesTheFirstReviewForTodayInTheAppTimeZone() {
        when(userRepository.getReferenceById(USER_ID)).thenReturn(owner);
        when(vocabularyRepository.save(any(Vocabulary.class))).thenAnswer(i -> i.getArgument(0));

        service.create(USER_ID, request("dom", "ev"));

        ArgumentCaptor<ReviewProgress> progress = ArgumentCaptor.forClass(ReviewProgress.class);
        verify(reviewProgressRepository).save(progress.capture());
        assertThat(progress.getValue().getNextReviewDate()).isEqualTo(LocalDate.of(2026, 3, 10));
        assertThat(progress.getValue().getStatus()).isEqualTo(LearningStatus.NEW);
        assertThat(progress.getValue().getEasinessFactor()).isEqualTo(2.5);
    }

    @Test
    void createRejectsTheSameWordWithTheSameTranslation() {
        when(vocabularyRepository.existsByUserIdAndPolishWordIgnoreCaseAndTurkishTranslationIgnoreCase(
                USER_ID, "dom", "ev")).thenReturn(true);

        assertThatThrownBy(() -> service.create(USER_ID, request("dom", "ev")))
                .isInstanceOfSatisfying(DuplicateResourceException.class,
                        ex -> assertThat(ex.getCode()).isEqualTo(ErrorCode.VOCABULARY_DUPLICATE));

        verify(vocabularyRepository, never()).save(any());
        verify(reviewProgressRepository, never()).save(any());
    }

    @Test
    void getReturnsNotFoundForAWordOfAnotherUser() {
        // The repository only finds a word when the id AND the owner match.
        when(vocabularyRepository.findByIdAndUserId(WORD_ID, OTHER_USER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.get(OTHER_USER_ID, WORD_ID))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateChangesTheFieldsOfAnOwnedWord() {
        Vocabulary existing = new Vocabulary(owner, "dom", "ev", WordCategory.NOUN, Difficulty.EASY);
        existing.setNotes("old note");
        when(vocabularyRepository.findByIdAndUserId(WORD_ID, USER_ID)).thenReturn(Optional.of(existing));

        service.update(USER_ID, WORD_ID, new VocabularyRequest(
                "biegać", "koşmak", "to run", null, null, WordCategory.VERB, Difficulty.HARD, ""));

        assertThat(existing.getPolishWord()).isEqualTo("biegać");
        assertThat(existing.getTurkishTranslation()).isEqualTo("koşmak");
        assertThat(existing.getCategory()).isEqualTo(WordCategory.VERB);
        assertThat(existing.getDifficulty()).isEqualTo(Difficulty.HARD);
        assertThat(existing.getNotes()).isNull();                     // cleared by the empty value
    }

    @Test
    void updateRejectsAWordOfAnotherUserWithoutChangingAnything() {
        when(vocabularyRepository.findByIdAndUserId(WORD_ID, OTHER_USER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(OTHER_USER_ID, WORD_ID, request("x", "y")))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateRejectsTurningAWordIntoADuplicateOfAnotherOne() {
        Vocabulary existing = new Vocabulary(owner, "dom", "ev", WordCategory.NOUN, Difficulty.EASY);
        when(vocabularyRepository.findByIdAndUserId(WORD_ID, USER_ID)).thenReturn(Optional.of(existing));
        when(vocabularyRepository.existsByUserIdAndPolishWordIgnoreCaseAndTurkishTranslationIgnoreCaseAndIdNot(
                USER_ID, "kot", "kedi", WORD_ID)).thenReturn(true);

        assertThatThrownBy(() -> service.update(USER_ID, WORD_ID, request("kot", "kedi")))
                .isInstanceOf(DuplicateResourceException.class);

        assertThat(existing.getPolishWord()).isEqualTo("dom");
    }

    @Test
    void deleteRemovesAnOwnedWord() {
        Vocabulary existing = new Vocabulary(owner, "dom", "ev", WordCategory.NOUN, Difficulty.EASY);
        when(vocabularyRepository.findByIdAndUserId(WORD_ID, USER_ID)).thenReturn(Optional.of(existing));

        service.delete(USER_ID, WORD_ID);

        verify(vocabularyRepository).delete(existing);
    }

    @Test
    void deleteRejectsAWordOfAnotherUser() {
        when(vocabularyRepository.findByIdAndUserId(WORD_ID, OTHER_USER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(OTHER_USER_ID, WORD_ID))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(vocabularyRepository, never()).delete(any(Vocabulary.class));
    }

    @Test
    void listKeepsPagingValuesInASafeRange() {
        when(vocabularyRepository.search(eq(USER_ID), isNull(), isNull(), eq("%"), any(Pageable.class)))
                .thenReturn(Page.empty());

        service.list(USER_ID, null, null, null, VocabularySort.NEWEST, -5, 100_000);

        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(vocabularyRepository).search(eq(USER_ID), isNull(), isNull(), eq("%"), pageable.capture());
        assertThat(pageable.getValue().getPageNumber()).isZero();
        assertThat(pageable.getValue().getPageSize()).isEqualTo(VocabularyService.MAX_PAGE_SIZE);
    }

    @Test
    void searchTextIsLowercasedAndItsWildcardsAreEscaped() {
        assertThat(VocabularyService.toLikePattern(null)).isEqualTo("%");
        assertThat(VocabularyService.toLikePattern("   ")).isEqualTo("%");
        assertThat(VocabularyService.toLikePattern(" Dom ")).isEqualTo("%dom%");
        assertThat(VocabularyService.toLikePattern("100%_a")).isEqualTo("%100\\%\\_a%");
    }
}

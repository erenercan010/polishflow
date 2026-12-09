package com.polishflow.service;

import com.polishflow.dto.PageResponse;
import com.polishflow.dto.VocabularyRequest;
import com.polishflow.dto.VocabularyResponse;
import com.polishflow.dto.VocabularySort;
import com.polishflow.entity.Difficulty;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Locale;

/**
 * Every method takes the id of the logged-in user and only ever touches that
 * user's words. A word that exists but belongs to someone else is reported as
 * "not found", so its existence is not revealed.
 */
@Service
public class VocabularyService {

    static final int MAX_PAGE_SIZE = 100;

    private final VocabularyRepository vocabularyRepository;
    private final ReviewProgressRepository reviewProgressRepository;
    private final UserRepository userRepository;
    private final Clock clock;

    public VocabularyService(VocabularyRepository vocabularyRepository,
                             ReviewProgressRepository reviewProgressRepository,
                             UserRepository userRepository,
                             Clock clock) {
        this.vocabularyRepository = vocabularyRepository;
        this.reviewProgressRepository = reviewProgressRepository;
        this.userRepository = userRepository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public PageResponse<VocabularyResponse> list(Long userId, String search, WordCategory category,
                                                 Difficulty difficulty, VocabularySort sort,
                                                 int page, int size) {
        // Never trust paging numbers from the client: keep them in a sane range.
        int safePage = Math.max(page, 0);
        int safeSize = Math.clamp(size, 1, MAX_PAGE_SIZE);
        Pageable pageable = PageRequest.of(safePage, safeSize, sort.toSort());

        Page<Vocabulary> result = vocabularyRepository.search(
                userId, category, difficulty, toLikePattern(search), pageable);
        return PageResponse.from(result, VocabularyResponse::from);
    }

    @Transactional(readOnly = true)
    public VocabularyResponse get(Long userId, Long vocabularyId) {
        return VocabularyResponse.from(findOwned(userId, vocabularyId));
    }

    @Transactional
    public VocabularyResponse create(Long userId, VocabularyRequest request) {
        String polishWord = request.polishWord().trim();
        String turkishTranslation = request.turkishTranslation().trim();

        if (vocabularyRepository.existsByUserIdAndPolishWordIgnoreCaseAndTurkishTranslationIgnoreCase(
                userId, polishWord, turkishTranslation)) {
            throw duplicate();
        }

        // getReferenceById gives a placeholder carrying only the id; no SELECT
        // is needed just to fill in the user_id column.
        User owner = userRepository.getReferenceById(userId);
        Vocabulary vocabulary = new Vocabulary(owner, polishWord, turkishTranslation,
                request.category(), request.difficulty());
        applyOptionalFields(vocabulary, request);
        Vocabulary saved = vocabularyRepository.save(vocabulary);

        // A new word is immediately available for its first review.
        reviewProgressRepository.save(new ReviewProgress(saved, LocalDate.now(clock)));

        return VocabularyResponse.from(saved);
    }

    @Transactional
    public VocabularyResponse update(Long userId, Long vocabularyId, VocabularyRequest request) {
        Vocabulary vocabulary = findOwned(userId, vocabularyId);
        String polishWord = request.polishWord().trim();
        String turkishTranslation = request.turkishTranslation().trim();

        if (vocabularyRepository.existsByUserIdAndPolishWordIgnoreCaseAndTurkishTranslationIgnoreCaseAndIdNot(
                userId, polishWord, turkishTranslation, vocabularyId)) {
            throw duplicate();
        }

        vocabulary.setPolishWord(polishWord);
        vocabulary.setTurkishTranslation(turkishTranslation);
        vocabulary.setCategory(request.category());
        vocabulary.setDifficulty(request.difficulty());
        applyOptionalFields(vocabulary, request);

        // No save() call: inside a transaction Hibernate notices the changed
        // fields and writes the UPDATE itself when the method returns.
        return VocabularyResponse.from(vocabulary);
    }

    @Transactional
    public void delete(Long userId, Long vocabularyId) {
        // The word's review progress is removed by the database (ON DELETE CASCADE).
        vocabularyRepository.delete(findOwned(userId, vocabularyId));
    }

    private Vocabulary findOwned(Long userId, Long vocabularyId) {
        return vocabularyRepository.findByIdAndUserId(vocabularyId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Vocabulary not found"));
    }

    private void applyOptionalFields(Vocabulary vocabulary, VocabularyRequest request) {
        vocabulary.setEnglishTranslation(blankToNull(request.englishTranslation()));
        vocabulary.setExampleSentence(blankToNull(request.exampleSentence()));
        vocabulary.setExampleTranslation(blankToNull(request.exampleTranslation()));
        vocabulary.setNotes(blankToNull(request.notes()));
    }

    private DuplicateResourceException duplicate() {
        return new DuplicateResourceException(ErrorCode.VOCABULARY_DUPLICATE,
                "This word with this translation already exists");
    }

    /** Stores "nothing entered" as NULL rather than as an empty string. */
    private static String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    /**
     * Builds the pattern for SQL LIKE. In LIKE, % and _ are wildcards, so if
     * the user types them they are escaped to be searched for literally.
     */
    static String toLikePattern(String search) {
        if (search == null || search.isBlank()) {
            return "%";
        }
        String escaped = search.trim().toLowerCase(Locale.ROOT)
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + escaped + "%";
    }
}

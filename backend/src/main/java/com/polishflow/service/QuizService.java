package com.polishflow.service;

import com.polishflow.dto.QuizQuestionResponse;
import com.polishflow.dto.QuizResultRequest;
import com.polishflow.dto.QuizResultResponse;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Random;

/**
 * Practice quizzes about the words the user has already met.
 * <p>
 * Design decision: questions are sent together with their answers and the
 * browser checks them. That gives instant feedback without a request per
 * answer and keeps the server stateless. The price is that a result could be
 * faked by calling the API directly, but the only person fooled would be the
 * learner. Competitive features such as a leaderboard would need the server
 * to check every answer instead.
 */
@Service
public class QuizService {

    /** Fewer words than this cannot fill four different options. */
    static final int MIN_LEARNED_WORDS = 4;
    static final int MIN_QUESTIONS = 4;
    static final int MAX_QUESTIONS = 20;

    private final ReviewProgressRepository reviewProgressRepository;
    private final CatalogItemRepository catalogItemRepository;
    private final QuizResultRepository quizResultRepository;
    private final DailyActivityRepository dailyActivityRepository;
    private final UserRepository userRepository;
    private final Clock clock;
    private final Random random;

    @Autowired
    public QuizService(ReviewProgressRepository reviewProgressRepository,
                       CatalogItemRepository catalogItemRepository, QuizResultRepository quizResultRepository,
                       DailyActivityRepository dailyActivityRepository, UserRepository userRepository,
                       Clock clock) {
        this(reviewProgressRepository, catalogItemRepository, quizResultRepository, dailyActivityRepository,
                userRepository, clock, new SecureRandom());
    }

    /** For tests: a seeded Random makes the generated quiz predictable. */
    QuizService(ReviewProgressRepository reviewProgressRepository, CatalogItemRepository catalogItemRepository,
                QuizResultRepository quizResultRepository, DailyActivityRepository dailyActivityRepository,
                UserRepository userRepository, Clock clock, Random random) {
        this.reviewProgressRepository = reviewProgressRepository;
        this.catalogItemRepository = catalogItemRepository;
        this.quizResultRepository = quizResultRepository;
        this.dailyActivityRepository = dailyActivityRepository;
        this.userRepository = userRepository;
        this.clock = clock;
        this.random = random;
    }

    @Transactional(readOnly = true)
    public List<QuizQuestionResponse> generate(Long userId, int size) {
        List<CatalogItem> learned = reviewProgressRepository.findAllWithItems(userId).stream()
                .map(ReviewProgress::getCatalogItem)
                .toList();
        if (learned.size() < MIN_LEARNED_WORDS) {
            throw new NotEnoughWordsException(MIN_LEARNED_WORDS);
        }
        return QuizGenerator.generate(learned, catalogItemRepository.findAllWithLessons(),
                Math.clamp(size, MIN_QUESTIONS, MAX_QUESTIONS), random);
    }

    @Transactional
    public QuizResultResponse saveResult(Long userId, QuizResultRequest request) {
        // A reference is enough to set the foreign key; it does not load the user.
        User user = userRepository.getReferenceById(userId);
        QuizResult saved = quizResultRepository.save(new QuizResult(user, request.totalQuestions(),
                request.correctAnswers(), request.durationSeconds()));

        LocalDate today = LocalDate.now(clock);
        DailyActivity activity = dailyActivityRepository.findByUserIdAndActivityDate(userId, today)
                .orElseGet(() -> new DailyActivity(user, today));
        activity.setQuizzesCompleted(activity.getQuizzesCompleted() + 1);
        dailyActivityRepository.save(activity);

        return QuizResultResponse.from(saved);
    }
}

package com.polishflow.service;

import com.polishflow.dto.GoalResponse;
import com.polishflow.entity.DailyGoal;
import com.polishflow.repository.DailyGoalRepository;
import com.polishflow.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * The daily review goal. A goal row is only created when the user changes it;
 * reading never writes, and a user without a row has the default goal.
 */
@Service
public class GoalService {

    private final DailyGoalRepository dailyGoalRepository;
    private final UserRepository userRepository;

    public GoalService(DailyGoalRepository dailyGoalRepository, UserRepository userRepository) {
        this.dailyGoalRepository = dailyGoalRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public int dailyReviewsGoal(Long userId) {
        return dailyGoalRepository.findByUserId(userId)
                .map(DailyGoal::getDailyReviewsGoal)
                .orElse(DailyGoal.DEFAULT_REVIEWS_GOAL);
    }

    @Transactional(readOnly = true)
    public GoalResponse getGoal(Long userId) {
        return new GoalResponse(dailyReviewsGoal(userId));
    }

    @Transactional
    public GoalResponse updateGoal(Long userId, int dailyReviewsGoal) {
        DailyGoal goal = dailyGoalRepository.findByUserId(userId)
                .orElseGet(() -> new DailyGoal(userRepository.getReferenceById(userId)));
        goal.setDailyReviewsGoal(dailyReviewsGoal);
        dailyGoalRepository.save(goal);
        return new GoalResponse(dailyReviewsGoal);
    }
}

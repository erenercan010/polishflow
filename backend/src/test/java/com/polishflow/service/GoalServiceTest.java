package com.polishflow.service;

import com.polishflow.entity.DailyGoal;
import com.polishflow.entity.User;
import com.polishflow.repository.DailyGoalRepository;
import com.polishflow.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GoalServiceTest {

    @Mock
    private DailyGoalRepository dailyGoalRepository;
    @Mock
    private UserRepository userRepository;
    @InjectMocks
    private GoalService service;

    @Test
    void withoutASavedGoalTheDefaultApplies() {
        when(dailyGoalRepository.findByUserId(7L)).thenReturn(Optional.empty());

        assertThat(service.dailyReviewsGoal(7L)).isEqualTo(DailyGoal.DEFAULT_REVIEWS_GOAL);
    }

    @Test
    void theFirstChangeCreatesTheGoalRow() {
        User user = new User("eren", "eren@example.com", "hash");
        when(dailyGoalRepository.findByUserId(7L)).thenReturn(Optional.empty());
        when(userRepository.getReferenceById(7L)).thenReturn(user);

        service.updateGoal(7L, 40);

        ArgumentCaptor<DailyGoal> saved = ArgumentCaptor.forClass(DailyGoal.class);
        verify(dailyGoalRepository).save(saved.capture());
        assertThat(saved.getValue().getDailyReviewsGoal()).isEqualTo(40);
        assertThat(saved.getValue().getUser()).isSameAs(user);
    }
}

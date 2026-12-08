package com.polishflow.repository;

import com.polishflow.entity.DailyGoal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DailyGoalRepository extends JpaRepository<DailyGoal, Long> {

    Optional<DailyGoal> findByUserId(Long userId);
}

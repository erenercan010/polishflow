package com.polishflow.controller;

import com.polishflow.dto.GoalRequest;
import com.polishflow.dto.GoalResponse;
import com.polishflow.dto.StatsResponse;
import com.polishflow.security.AuthenticatedUser;
import com.polishflow.service.GoalService;
import com.polishflow.service.StatsService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Statistics and goals")
public class StatsController {

    private final StatsService statsService;
    private final GoalService goalService;

    public StatsController(StatsService statsService, GoalService goalService) {
        this.statsService = statsService;
        this.goalService = goalService;
    }

    @GetMapping("/api/stats")
    public StatsResponse stats(@AuthenticationPrincipal AuthenticatedUser currentUser) {
        return statsService.getStats(currentUser.id());
    }

    @GetMapping("/api/goals")
    public GoalResponse goal(@AuthenticationPrincipal AuthenticatedUser currentUser) {
        return goalService.getGoal(currentUser.id());
    }

    @PutMapping("/api/goals")
    public GoalResponse updateGoal(@AuthenticationPrincipal AuthenticatedUser currentUser,
                                   @Valid @RequestBody GoalRequest request) {
        return goalService.updateGoal(currentUser.id(), request.dailyReviewsGoal());
    }
}

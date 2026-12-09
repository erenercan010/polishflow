package com.polishflow.controller;

import com.polishflow.dto.TodayResponse;
import com.polishflow.security.AuthenticatedUser;
import com.polishflow.service.DailyLessonService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/lessons/today")
@Tag(name = "Daily lesson")
public class DailyLessonController {

    private final DailyLessonService dailyLessonService;

    public DailyLessonController(DailyLessonService dailyLessonService) {
        this.dailyLessonService = dailyLessonService;
    }

    /** Today's lesson plus the numbers shown next to it (streak, reviews due, level progress). */
    @GetMapping
    public TodayResponse today(@AuthenticationPrincipal AuthenticatedUser currentUser) {
        return dailyLessonService.getToday(currentUser.id());
    }

    @PostMapping("/complete")
    public TodayResponse complete(@AuthenticationPrincipal AuthenticatedUser currentUser) {
        return dailyLessonService.completeToday(currentUser.id());
    }
}

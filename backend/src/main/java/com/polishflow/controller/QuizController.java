package com.polishflow.controller;

import com.polishflow.dto.QuizQuestionResponse;
import com.polishflow.dto.QuizResultRequest;
import com.polishflow.dto.QuizResultResponse;
import com.polishflow.security.AuthenticatedUser;
import com.polishflow.service.QuizService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/quizzes")
@Tag(name = "Quizzes")
public class QuizController {

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    /** A new quiz about the user's learned words. POST because every call creates a different quiz. */
    @PostMapping
    public List<QuizQuestionResponse> create(@AuthenticationPrincipal AuthenticatedUser currentUser,
                                             @RequestParam(defaultValue = "10") int size) {
        return quizService.generate(currentUser.id(), size);
    }

    @PostMapping("/results")
    @ResponseStatus(HttpStatus.CREATED)
    public QuizResultResponse saveResult(@AuthenticationPrincipal AuthenticatedUser currentUser,
                                         @Valid @RequestBody QuizResultRequest request) {
        return quizService.saveResult(currentUser.id(), request);
    }
}

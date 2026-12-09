package com.polishflow.controller;

import com.polishflow.dto.ReviewCardResponse;
import com.polishflow.dto.ReviewRequest;
import com.polishflow.dto.ReviewResultResponse;
import com.polishflow.security.AuthenticatedUser;
import com.polishflow.service.ReviewService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@Tag(name = "Reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    /** The cards due today, most overdue first. */
    @GetMapping("/due")
    public List<ReviewCardResponse> due(@AuthenticationPrincipal AuthenticatedUser currentUser,
                                        @RequestParam(defaultValue = "20") int limit) {
        return reviewService.dueCards(currentUser.id(), limit);
    }

    /** Answers one card. The id is the catalog item's id. */
    @PostMapping("/{catalogItemId}")
    public ReviewResultResponse review(@AuthenticationPrincipal AuthenticatedUser currentUser,
                                       @PathVariable Long catalogItemId,
                                       @Valid @RequestBody ReviewRequest request) {
        return reviewService.review(currentUser.id(), catalogItemId, request.rating());
    }
}

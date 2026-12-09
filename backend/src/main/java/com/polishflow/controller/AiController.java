package com.polishflow.controller;

import com.polishflow.dto.AiExplanationResponse;
import com.polishflow.dto.AiStatusResponse;
import com.polishflow.security.AuthenticatedUser;
import com.polishflow.service.AiExplanationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "AI explanations (optional)")
public class AiController {

    private final AiExplanationService aiExplanationService;

    public AiController(AiExplanationService aiExplanationService) {
        this.aiExplanationService = aiExplanationService;
    }

    /** Lets the page show or hide AI buttons; never fails, even without a key. */
    @GetMapping("/api/ai/status")
    public AiStatusResponse status() {
        return aiExplanationService.status();
    }

    @PostMapping("/api/ai/explanations/{catalogItemId}")
    public AiExplanationResponse explain(@AuthenticationPrincipal AuthenticatedUser currentUser,
                                         @PathVariable Long catalogItemId) {
        return aiExplanationService.explain(currentUser.id(), catalogItemId);
    }
}

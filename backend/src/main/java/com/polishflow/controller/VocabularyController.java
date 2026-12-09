package com.polishflow.controller;

import com.polishflow.dto.PageResponse;
import com.polishflow.dto.VocabularyRequest;
import com.polishflow.dto.VocabularyResponse;
import com.polishflow.dto.VocabularySort;
import com.polishflow.entity.Difficulty;
import com.polishflow.entity.WordCategory;
import com.polishflow.security.AuthenticatedUser;
import com.polishflow.service.VocabularyService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/vocabulary")
@Tag(name = "Vocabulary")
public class VocabularyController {

    private final VocabularyService vocabularyService;

    public VocabularyController(VocabularyService vocabularyService) {
        this.vocabularyService = vocabularyService;
    }

    /** Example: GET /api/vocabulary?search=dom&category=NOUN&sort=WORD_ASC&page=0&size=20 */
    @GetMapping
    public PageResponse<VocabularyResponse> list(
            @AuthenticationPrincipal AuthenticatedUser currentUser,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) WordCategory category,
            @RequestParam(required = false) Difficulty difficulty,
            @RequestParam(defaultValue = "NEWEST") VocabularySort sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return vocabularyService.list(currentUser.id(), search, category, difficulty, sort, page, size);
    }

    @GetMapping("/{id}")
    public VocabularyResponse get(@AuthenticationPrincipal AuthenticatedUser currentUser,
                                  @PathVariable Long id) {
        return vocabularyService.get(currentUser.id(), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VocabularyResponse create(@AuthenticationPrincipal AuthenticatedUser currentUser,
                                     @Valid @RequestBody VocabularyRequest request) {
        return vocabularyService.create(currentUser.id(), request);
    }

    @PutMapping("/{id}")
    public VocabularyResponse update(@AuthenticationPrincipal AuthenticatedUser currentUser,
                                     @PathVariable Long id,
                                     @Valid @RequestBody VocabularyRequest request) {
        return vocabularyService.update(currentUser.id(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal AuthenticatedUser currentUser, @PathVariable Long id) {
        vocabularyService.delete(currentUser.id(), id);
    }
}

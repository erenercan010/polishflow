package com.polishflow.controller;

import com.polishflow.config.SecurityConfig;
import com.polishflow.dto.PageResponse;
import com.polishflow.dto.VocabularyResponse;
import com.polishflow.dto.VocabularySort;
import com.polishflow.entity.Difficulty;
import com.polishflow.entity.User;
import com.polishflow.entity.WordCategory;
import com.polishflow.exception.GlobalExceptionHandler;
import com.polishflow.exception.ResourceNotFoundException;
import com.polishflow.security.JwtService;
import com.polishflow.security.RestAuthenticationEntryPoint;
import com.polishflow.service.VocabularyService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(VocabularyController.class)
@Import({SecurityConfig.class, JwtService.class, RestAuthenticationEntryPoint.class, GlobalExceptionHandler.class})
class VocabularyControllerTest {

    private static final Long USER_ID = 7L;

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JwtService jwtService;
    @MockitoBean
    private VocabularyService vocabularyService;

    private static final VocabularyResponse DOM = new VocabularyResponse(100L, "dom", "ev", "house",
            null, null, WordCategory.NOUN, Difficulty.EASY, null,
            Instant.parse("2026-01-01T00:00:00Z"), Instant.parse("2026-01-01T00:00:00Z"));

    private String bearerToken() {
        User user = new User("eren", "eren@example.com", "hash");
        ReflectionTestUtils.setField(user, "id", USER_ID);
        return "Bearer " + jwtService.generateToken(user);
    }

    @Test
    void everyVocabularyEndpointRequiresAToken() throws Exception {
        mockMvc.perform(get("/api/vocabulary")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/vocabulary/100")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/vocabulary").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(delete("/api/vocabulary/100")).andExpect(status().isUnauthorized());

        verifyNoInteractions(vocabularyService);
    }

    @Test
    void listPassesTheTokenOwnerAndTheFiltersToTheService() throws Exception {
        when(vocabularyService.list(USER_ID, "dom", WordCategory.NOUN, Difficulty.EASY,
                VocabularySort.WORD_ASC, 1, 10))
                .thenReturn(new PageResponse<>(List.of(DOM), 1, 10, 11, 2));

        mockMvc.perform(get("/api/vocabulary")
                        .param("search", "dom").param("category", "NOUN").param("difficulty", "EASY")
                        .param("sort", "WORD_ASC").param("page", "1").param("size", "10")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].polishWord").value("dom"))
                .andExpect(jsonPath("$.totalElements").value(11))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    void listRejectsAnUnknownFilterValue() throws Exception {
        mockMvc.perform(get("/api/vocabulary").param("category", "BANANA")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));
    }

    @Test
    void createReturns201AndUsesTheTokenOwner() throws Exception {
        when(vocabularyService.create(eq(USER_ID), any())).thenReturn(DOM);

        mockMvc.perform(post("/api/vocabulary")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"polishWord": "dom", "turkishTranslation": "ev",
                                 "category": "NOUN", "difficulty": "EASY"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(100));
    }

    @Test
    void createRejectsMissingRequiredFields() throws Exception {
        mockMvc.perform(post("/api/vocabulary")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"polishWord": " ", "turkishTranslation": ""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.polishWord").exists())
                .andExpect(jsonPath("$.fieldErrors.turkishTranslation").exists())
                .andExpect(jsonPath("$.fieldErrors.category").exists())
                .andExpect(jsonPath("$.fieldErrors.difficulty").exists());

        verifyNoInteractions(vocabularyService);
    }

    @Test
    void wordOfAnotherUserIsReportedAsNotFound() throws Exception {
        when(vocabularyService.get(USER_ID, 999L)).thenThrow(new ResourceNotFoundException("Vocabulary not found"));

        mockMvc.perform(get("/api/vocabulary/999").header(HttpHeaders.AUTHORIZATION, bearerToken()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void deleteReturns204() throws Exception {
        mockMvc.perform(delete("/api/vocabulary/100").header(HttpHeaders.AUTHORIZATION, bearerToken()))
                .andExpect(status().isNoContent());

        verify(vocabularyService).delete(USER_ID, 100L);
    }

    @Test
    void deleteOfAnotherUsersWordReturns404() throws Exception {
        doThrow(new ResourceNotFoundException("Vocabulary not found")).when(vocabularyService).delete(USER_ID, 999L);

        mockMvc.perform(delete("/api/vocabulary/999").header(HttpHeaders.AUTHORIZATION, bearerToken()))
                .andExpect(status().isNotFound());
    }
}

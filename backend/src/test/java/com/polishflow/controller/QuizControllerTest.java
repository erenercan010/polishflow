package com.polishflow.controller;

import com.polishflow.config.SecurityConfig;
import com.polishflow.dto.QuizResultResponse;
import com.polishflow.entity.User;
import com.polishflow.exception.GlobalExceptionHandler;
import com.polishflow.exception.NotEnoughWordsException;
import com.polishflow.security.JwtService;
import com.polishflow.security.RestAuthenticationEntryPoint;
import com.polishflow.service.QuizService;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(QuizController.class)
@Import({SecurityConfig.class, JwtService.class, RestAuthenticationEntryPoint.class, GlobalExceptionHandler.class})
class QuizControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private QuizService quizService;

    @Test
    void quizzesRequireALogin() throws Exception {
        mockMvc.perform(post("/api/quizzes")).andExpect(status().isUnauthorized());
        verifyNoInteractions(quizService);
    }

    @Test
    void tooFewWordsIs409() throws Exception {
        when(quizService.generate(7L, 10)).thenThrow(new NotEnoughWordsException(4));

        mockMvc.perform(post("/api/quizzes").header(HttpHeaders.AUTHORIZATION, bearer()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("NOT_ENOUGH_WORDS"));
    }

    @Test
    void aResultIsSavedWith201() throws Exception {
        when(quizService.saveResult(eq(7L), any())).thenReturn(
                new QuizResultResponse(1L, 10, 8, 80, 60, Instant.parse("2026-12-09T09:00:00Z")));

        mockMvc.perform(post("/api/quizzes/results")
                        .header(HttpHeaders.AUTHORIZATION, bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"totalQuestions": 10, "correctAnswers": 8, "durationSeconds": 60}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.scorePercentage").value(80));
    }

    @Test
    void moreCorrectAnswersThanQuestionsIsRejected() throws Exception {
        mockMvc.perform(post("/api/quizzes/results")
                        .header(HttpHeaders.AUTHORIZATION, bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"totalQuestions": 5, "correctAnswers": 9, "durationSeconds": 60}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.consistent").exists());

        verifyNoInteractions(quizService);
    }

    private String bearer() {
        User user = new User("eren", "eren@example.com", "hash");
        ReflectionTestUtils.setField(user, "id", 7L);
        return "Bearer " + jwtService.generateToken(user);
    }
}

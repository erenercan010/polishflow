package com.polishflow.controller;

import com.polishflow.config.SecurityConfig;
import com.polishflow.dto.ReviewResultResponse;
import com.polishflow.entity.LearningStatus;
import com.polishflow.entity.ReviewRating;
import com.polishflow.entity.User;
import com.polishflow.exception.GlobalExceptionHandler;
import com.polishflow.exception.ReviewNotDueException;
import com.polishflow.security.JwtService;
import com.polishflow.security.RestAuthenticationEntryPoint;
import com.polishflow.service.ReviewService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReviewController.class)
@Import({SecurityConfig.class, JwtService.class, RestAuthenticationEntryPoint.class, GlobalExceptionHandler.class})
class ReviewControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private ReviewService reviewService;

    @Test
    void reviewsRequireALogin() throws Exception {
        mockMvc.perform(get("/api/reviews/due")).andExpect(status().isUnauthorized());
        verifyNoInteractions(reviewService);
    }

    @Test
    void dueCardsAreListedForTheUserInTheToken() throws Exception {
        when(reviewService.dueCards(7L, 20)).thenReturn(List.of());

        mockMvc.perform(get("/api/reviews/due").header(HttpHeaders.AUTHORIZATION, bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void anAnswerIsAppliedForTheUserInTheToken() throws Exception {
        when(reviewService.review(7L, 11L, ReviewRating.GOOD)).thenReturn(
                new ReviewResultResponse(LearningStatus.REVIEW, 1, LocalDate.of(2026, 12, 10), 2));

        mockMvc.perform(post("/api/reviews/11")
                        .header(HttpHeaders.AUTHORIZATION, bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"rating": "GOOD"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nextReviewDate").value("2026-12-10"))
                .andExpect(jsonPath("$.remainingDue").value(2));
    }

    @Test
    void aMissingOrUnknownRatingIsRejected() throws Exception {
        mockMvc.perform(post("/api/reviews/11")
                        .header(HttpHeaders.AUTHORIZATION, bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/reviews/11")
                        .header(HttpHeaders.AUTHORIZATION, bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"rating": "PERFECT"}
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(reviewService);
    }

    @Test
    void answeringACardThatIsNotDueIs409() throws Exception {
        when(reviewService.review(7L, 11L, ReviewRating.EASY)).thenThrow(new ReviewNotDueException());

        mockMvc.perform(post("/api/reviews/11")
                        .header(HttpHeaders.AUTHORIZATION, bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"rating": "EASY"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("REVIEW_NOT_DUE"));
    }

    private String bearer() {
        User user = new User("eren", "eren@example.com", "hash");
        ReflectionTestUtils.setField(user, "id", 7L);
        return "Bearer " + jwtService.generateToken(user);
    }
}

package com.polishflow.controller;

import com.polishflow.config.SecurityConfig;
import com.polishflow.dto.GoalResponse;
import com.polishflow.entity.User;
import com.polishflow.exception.GlobalExceptionHandler;
import com.polishflow.security.JwtService;
import com.polishflow.security.RestAuthenticationEntryPoint;
import com.polishflow.service.GoalService;
import com.polishflow.service.StatsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StatsController.class)
@Import({SecurityConfig.class, JwtService.class, RestAuthenticationEntryPoint.class, GlobalExceptionHandler.class})
class StatsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private StatsService statsService;

    @MockitoBean
    private GoalService goalService;

    @Test
    void statisticsRequireALogin() throws Exception {
        mockMvc.perform(get("/api/stats")).andExpect(status().isUnauthorized());
        verifyNoInteractions(statsService);
    }

    @Test
    void theGoalIsUpdatedForTheLoggedInUser() throws Exception {
        when(goalService.updateGoal(7L, 30)).thenReturn(new GoalResponse(30));

        mockMvc.perform(put("/api/goals")
                        .header(HttpHeaders.AUTHORIZATION, bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dailyReviewsGoal\": 30}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dailyReviewsGoal").value(30));
    }

    @Test
    void aGoalOutsideTheLimitsIsRejected() throws Exception {
        mockMvc.perform(put("/api/goals")
                        .header(HttpHeaders.AUTHORIZATION, bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dailyReviewsGoal\": 1000}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.dailyReviewsGoal").exists());
        verifyNoInteractions(goalService);
    }

    private String bearer() {
        User user = new User("eren", "eren@example.com", "hash");
        ReflectionTestUtils.setField(user, "id", 7L);
        return "Bearer " + jwtService.generateToken(user);
    }
}

package com.polishflow.controller;

import com.polishflow.config.SecurityConfig;
import com.polishflow.dto.TodayResponse;
import com.polishflow.entity.CefrLevel;
import com.polishflow.entity.User;
import com.polishflow.exception.GlobalExceptionHandler;
import com.polishflow.exception.LevelNotSelectedException;
import com.polishflow.security.JwtService;
import com.polishflow.security.RestAuthenticationEntryPoint;
import com.polishflow.service.DailyLessonService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DailyLessonController.class)
@Import({SecurityConfig.class, JwtService.class, RestAuthenticationEntryPoint.class, GlobalExceptionHandler.class})
class DailyLessonControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private DailyLessonService dailyLessonService;

    private static final TodayResponse NO_LESSON =
            new TodayResponse(LocalDate.of(2026, 12, 9), CefrLevel.A1, null, 3, 3, 4, 5, 20, 2);

    @Test
    void todayRequiresALogin() throws Exception {
        mockMvc.perform(get("/api/lessons/today")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/lessons/today/complete")).andExpect(status().isUnauthorized());

        verifyNoInteractions(dailyLessonService);
    }

    @Test
    void todayIsLoadedForTheUserInTheToken() throws Exception {
        when(dailyLessonService.getToday(7L)).thenReturn(NO_LESSON);

        mockMvc.perform(get("/api/lessons/today").header(HttpHeaders.AUTHORIZATION, bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.date").value("2026-12-09"))
                .andExpect(jsonPath("$.reviewsDue").value(4))
                .andExpect(jsonPath("$.currentStreak").value(2));
    }

    @Test
    void completeIsForTheUserInTheToken() throws Exception {
        when(dailyLessonService.completeToday(7L)).thenReturn(NO_LESSON);

        mockMvc.perform(post("/api/lessons/today/complete").header(HttpHeaders.AUTHORIZATION, bearer()))
                .andExpect(status().isOk());
    }

    @Test
    void withoutALevelTheAnswerIs409() throws Exception {
        when(dailyLessonService.getToday(7L)).thenThrow(new LevelNotSelectedException());

        mockMvc.perform(get("/api/lessons/today").header(HttpHeaders.AUTHORIZATION, bearer()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("LEVEL_NOT_SELECTED"));
    }

    private String bearer() {
        User user = new User("eren", "eren@example.com", "hash");
        ReflectionTestUtils.setField(user, "id", 7L);
        return "Bearer " + jwtService.generateToken(user);
    }
}

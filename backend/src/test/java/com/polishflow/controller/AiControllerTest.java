package com.polishflow.controller;

import com.polishflow.config.SecurityConfig;
import com.polishflow.dto.AiStatusResponse;
import com.polishflow.entity.User;
import com.polishflow.exception.AiDisabledException;
import com.polishflow.exception.AiLimitReachedException;
import com.polishflow.exception.AiUnavailableException;
import com.polishflow.exception.GlobalExceptionHandler;
import com.polishflow.security.JwtService;
import com.polishflow.security.RestAuthenticationEntryPoint;
import com.polishflow.service.AiExplanationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AiController.class)
@Import({SecurityConfig.class, JwtService.class, RestAuthenticationEntryPoint.class, GlobalExceptionHandler.class})
class AiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private AiExplanationService aiExplanationService;

    @Test
    void explanationsRequireALogin() throws Exception {
        mockMvc.perform(post("/api/ai/explanations/1")).andExpect(status().isUnauthorized());
        verifyNoInteractions(aiExplanationService);
    }

    @Test
    void statusSaysWhetherAiIsAvailable() throws Exception {
        when(aiExplanationService.status()).thenReturn(new AiStatusResponse(false, 20));

        mockMvc.perform(get("/api/ai/status").header(HttpHeaders.AUTHORIZATION, bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabled").value(false));
    }

    @Test
    void failuresHaveTheirOwnCodes() throws Exception {
        when(aiExplanationService.explain(7L, 1L)).thenThrow(new AiDisabledException());
        when(aiExplanationService.explain(7L, 2L)).thenThrow(new AiUnavailableException());
        when(aiExplanationService.explain(7L, 3L)).thenThrow(new AiLimitReachedException(20));

        mockMvc.perform(post("/api/ai/explanations/1").header(HttpHeaders.AUTHORIZATION, bearer()))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.code").value("AI_DISABLED"));
        mockMvc.perform(post("/api/ai/explanations/2").header(HttpHeaders.AUTHORIZATION, bearer()))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.code").value("AI_UNAVAILABLE"));
        mockMvc.perform(post("/api/ai/explanations/3").header(HttpHeaders.AUTHORIZATION, bearer()))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.code").value("AI_LIMIT_REACHED"));
    }

    private String bearer() {
        User user = new User("eren", "eren@example.com", "hash");
        ReflectionTestUtils.setField(user, "id", 7L);
        return "Bearer " + jwtService.generateToken(user);
    }
}

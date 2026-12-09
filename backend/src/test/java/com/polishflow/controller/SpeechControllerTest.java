package com.polishflow.controller;

import com.polishflow.config.SecurityConfig;
import com.polishflow.entity.User;
import com.polishflow.exception.GlobalExceptionHandler;
import com.polishflow.exception.TtsDisabledException;
import com.polishflow.exception.TtsLimitReachedException;
import com.polishflow.exception.TtsUnavailableException;
import com.polishflow.security.JwtService;
import com.polishflow.security.RestAuthenticationEntryPoint;
import com.polishflow.service.SpeechService;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SpeechController.class)
@Import({SecurityConfig.class, JwtService.class, RestAuthenticationEntryPoint.class, GlobalExceptionHandler.class})
class SpeechControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private SpeechService speechService;

    @Test
    void audioRequiresALogin() throws Exception {
        mockMvc.perform(get("/api/tts").param("text", "kawa")).andExpect(status().isUnauthorized());
        verifyNoInteractions(speechService);
    }

    @Test
    void returnsMp3ForPolishText() throws Exception {
        byte[] mp3 = {1, 2, 3};
        when(speechService.speak(7L, "Cześć, jak się masz?", true)).thenReturn(mp3);

        mockMvc.perform(get("/api/tts").param("text", "Cześć, jak się masz?").param("slow", "true")
                        .header(HttpHeaders.AUTHORIZATION, bearer()))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "audio/mpeg"))
                .andExpect(content().bytes(mp3));
    }

    @Test
    void statusNamesTheVoice() throws Exception {
        when(speechService.isEnabled()).thenReturn(true);
        when(speechService.voice()).thenReturn("pl-PL-ZofiaNeural");

        mockMvc.perform(get("/api/tts/status").header(HttpHeaders.AUTHORIZATION, bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabled").value(true))
                .andExpect(jsonPath("$.voice").value("pl-PL-ZofiaNeural"));
    }

    @Test
    void emptyOrTooLongTextIsRejected() throws Exception {
        mockMvc.perform(get("/api/tts").param("text", " ").header(HttpHeaders.AUTHORIZATION, bearer()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
        mockMvc.perform(get("/api/tts").param("text", "a".repeat(301)).header(HttpHeaders.AUTHORIZATION, bearer()))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/tts").header(HttpHeaders.AUTHORIZATION, bearer()))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(speechService);
    }

    @Test
    void failuresHaveTheirOwnCodes() throws Exception {
        when(speechService.speak(7L, "a", false)).thenThrow(new TtsDisabledException());
        when(speechService.speak(7L, "b", false)).thenThrow(new TtsUnavailableException());
        when(speechService.speak(7L, "c", false)).thenThrow(new TtsLimitReachedException(300));

        mockMvc.perform(get("/api/tts").param("text", "a").header(HttpHeaders.AUTHORIZATION, bearer()))
                .andExpect(status().isServiceUnavailable()).andExpect(jsonPath("$.code").value("TTS_DISABLED"));
        mockMvc.perform(get("/api/tts").param("text", "b").header(HttpHeaders.AUTHORIZATION, bearer()))
                .andExpect(status().isServiceUnavailable()).andExpect(jsonPath("$.code").value("TTS_UNAVAILABLE"));
        mockMvc.perform(get("/api/tts").param("text", "c").header(HttpHeaders.AUTHORIZATION, bearer()))
                .andExpect(status().isTooManyRequests()).andExpect(jsonPath("$.code").value("TTS_LIMIT_REACHED"));
    }

    private String bearer() {
        User user = new User("eren", "eren@example.com", "hash");
        ReflectionTestUtils.setField(user, "id", 7L);
        return "Bearer " + jwtService.generateToken(user);
    }
}

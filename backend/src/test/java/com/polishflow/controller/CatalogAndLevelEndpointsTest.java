package com.polishflow.controller;

import com.polishflow.config.SecurityConfig;
import com.polishflow.dto.PageResponse;
import com.polishflow.dto.TopicResponse;
import com.polishflow.dto.UserResponse;
import com.polishflow.entity.CefrLevel;
import com.polishflow.entity.ItemType;
import com.polishflow.entity.User;
import com.polishflow.exception.GlobalExceptionHandler;
import com.polishflow.security.JwtService;
import com.polishflow.security.RestAuthenticationEntryPoint;
import com.polishflow.service.CatalogService;
import com.polishflow.service.UserService;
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

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({CatalogController.class, UserController.class})
@Import({SecurityConfig.class, JwtService.class, RestAuthenticationEntryPoint.class, GlobalExceptionHandler.class})
class CatalogAndLevelEndpointsTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private CatalogService catalogService;

    @MockitoBean
    private UserService userService;

    @Test
    void catalogRequiresALogin() throws Exception {
        mockMvc.perform(get("/api/catalog"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));

        verifyNoInteractions(catalogService);
    }

    @Test
    void catalogPassesFiltersToTheService() throws Exception {
        when(catalogService.search("chleb", CefrLevel.A1, "SHOPPING", ItemType.WORD, 1, 10))
                .thenReturn(new PageResponse<>(List.of(), 1, 10, 0, 0));

        mockMvc.perform(get("/api/catalog?search=chleb&level=A1&topic=SHOPPING&type=WORD&page=1&size=10")
                        .header(HttpHeaders.AUTHORIZATION, bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(1));
    }

    @Test
    void catalogRejectsALevelThatDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/catalog?level=C9").header(HttpHeaders.AUTHORIZATION, bearer()))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(catalogService);
    }

    @Test
    void topicsAreListed() throws Exception {
        when(catalogService.listTopics()).thenReturn(List.of(new TopicResponse("SHOPPING", "Alışveriş", "Shopping")));

        mockMvc.perform(get("/api/catalog/topics").header(HttpHeaders.AUTHORIZATION, bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].code").value("SHOPPING"));
    }

    @Test
    void levelIsChangedForTheUserInTheToken() throws Exception {
        when(userService.updateLevel(7L, CefrLevel.A2)).thenReturn(
                new UserResponse(7L, "eren", "eren@example.com", CefrLevel.A2, Instant.parse("2026-01-01T00:00:00Z")));

        mockMvc.perform(put("/api/users/me/level")
                        .header(HttpHeaders.AUTHORIZATION, bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cefrLevel": "A2"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cefrLevel").value("A2"));

        verify(userService).updateLevel(7L, CefrLevel.A2);
    }

    @Test
    void levelMustBeGivenAndValid() throws Exception {
        mockMvc.perform(put("/api/users/me/level")
                        .header(HttpHeaders.AUTHORIZATION, bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));

        mockMvc.perform(put("/api/users/me/level")
                        .header(HttpHeaders.AUTHORIZATION, bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cefrLevel": "C2"}
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    private String bearer() {
        User user = new User("eren", "eren@example.com", "hash");
        ReflectionTestUtils.setField(user, "id", 7L);
        return "Bearer " + jwtService.generateToken(user);
    }
}

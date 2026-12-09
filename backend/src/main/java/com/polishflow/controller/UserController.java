package com.polishflow.controller;

import com.polishflow.dto.UpdateLevelRequest;
import com.polishflow.dto.UserResponse;
import com.polishflow.security.AuthenticatedUser;
import com.polishflow.service.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * The id comes from the verified token, never from the URL or the request
     * body, so a user cannot ask for somebody else's profile.
     */
    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal AuthenticatedUser currentUser) {
        return userService.getProfile(currentUser.id());
    }

    /** Chooses or changes the level the user studies. */
    @PutMapping("/me/level")
    public UserResponse updateLevel(@AuthenticationPrincipal AuthenticatedUser currentUser,
                                    @Valid @RequestBody UpdateLevelRequest request) {
        return userService.updateLevel(currentUser.id(), request.cefrLevel());
    }
}

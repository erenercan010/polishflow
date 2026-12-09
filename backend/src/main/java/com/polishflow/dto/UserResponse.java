package com.polishflow.dto;

import com.polishflow.entity.CefrLevel;
import com.polishflow.entity.User;

import java.time.Instant;

/**
 * What the API reveals about a user. Entities are never returned directly:
 * that would send the password hash to the browser.
 */
public record UserResponse(Long id, String username, String email, CefrLevel cefrLevel, Instant createdAt) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getEmail(),
                user.getCefrLevel(), user.getCreatedAt());
    }
}

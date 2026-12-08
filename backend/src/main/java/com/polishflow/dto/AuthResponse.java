package com.polishflow.dto;

/** Returned after a successful registration or login. */
public record AuthResponse(String token, UserResponse user) {
}

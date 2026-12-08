package com.polishflow.security;

/**
 * The logged-in user as read from a valid token. Controllers receive it with
 * {@code @AuthenticationPrincipal AuthenticatedUser user} and pass
 * {@code user.id()} to services, which is how every query is limited to the
 * caller's own data.
 */
public record AuthenticatedUser(Long id, String username) {
}

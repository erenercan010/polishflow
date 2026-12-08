package com.polishflow.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Binds the "app.jwt.*" settings from application.yml to a typed object.
 *
 * @param secret            Base64-encoded signing key (at least 32 bytes)
 * @param expirationMinutes how long a token stays valid
 */
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(String secret, long expirationMinutes) {
}

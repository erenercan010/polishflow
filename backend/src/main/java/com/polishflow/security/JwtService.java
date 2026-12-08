package com.polishflow.security;

import com.polishflow.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

/**
 * Creates and checks JSON Web Tokens.
 *
 * A token is a small signed text containing the user's id and an expiry time.
 * Because only this server knows the secret key, nobody else can create or
 * change a token without the signature check failing. That lets the server
 * trust the token on later requests without keeping any session in memory.
 */
@Service
public class JwtService {

    private static final String USERNAME_CLAIM = "username";

    private final SecretKey signingKey;
    private final Duration validity;

    public JwtService(JwtProperties properties) {
        this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(properties.secret()));
        this.validity = Duration.ofMinutes(properties.expirationMinutes());
    }

    public String generateToken(User user) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(String.valueOf(user.getId()))
                .claim(USERNAME_CLAIM, user.getUsername())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(validity)))
                .signWith(signingKey)
                .compact();
    }

    /**
     * @return the user described by the token, or empty if the token is
     * malformed, expired, or was not signed with our key
     */
    public Optional<AuthenticatedUser> parseToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(signingKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            Long userId = Long.valueOf(claims.getSubject());
            return Optional.of(new AuthenticatedUser(userId, claims.get(USERNAME_CLAIM, String.class)));
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}

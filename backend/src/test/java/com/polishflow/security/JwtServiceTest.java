package com.polishflow.security;

import com.polishflow.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Base64;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private static final String SECRET = base64("test-only-secret-key-for-unit-tests-1234567890");
    private static final String OTHER_SECRET = base64("a-completely-different-key-for-tests-0987654321");

    private final JwtService jwtService = new JwtService(new JwtProperties(SECRET, 60));

    @Test
    void tokenRoundTripReturnsTheSameUser() {
        String token = jwtService.generateToken(userWithId(42L, "eren"));

        Optional<AuthenticatedUser> parsed = jwtService.parseToken(token);

        assertThat(parsed).contains(new AuthenticatedUser(42L, "eren"));
    }

    @Test
    void expiredTokenIsRejected() {
        // A validity of -1 minutes produces a token that expired a minute ago.
        JwtService expiredIssuer = new JwtService(new JwtProperties(SECRET, -1));
        String token = expiredIssuer.generateToken(userWithId(42L, "eren"));

        assertThat(jwtService.parseToken(token)).isEmpty();
    }

    @Test
    void tokenSignedWithAnotherKeyIsRejected() {
        JwtService attacker = new JwtService(new JwtProperties(OTHER_SECRET, 60));
        String forged = attacker.generateToken(userWithId(42L, "eren"));

        assertThat(jwtService.parseToken(forged)).isEmpty();
    }

    @Test
    void modifiedTokenIsRejected() {
        String token = jwtService.generateToken(userWithId(42L, "eren"));
        String[] parts = token.split("\\.");
        // Replace the payload (middle part) with one claiming to be user 1.
        String fakePayload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"sub\":\"1\",\"username\":\"admin\"}".getBytes());
        String tampered = parts[0] + "." + fakePayload + "." + parts[2];

        assertThat(jwtService.parseToken(tampered)).isEmpty();
    }

    @Test
    void garbageIsRejected() {
        assertThat(jwtService.parseToken("not-a-token")).isEmpty();
        assertThat(jwtService.parseToken("")).isEmpty();
    }

    private static User userWithId(Long id, String username) {
        User user = new User(username, username + "@example.com", "hash");
        // The id is normally assigned by the database, so tests set it directly.
        ReflectionTestUtils.setField(user, "id", id);
        return user;
    }

    private static String base64(String text) {
        return Base64.getEncoder().encodeToString(text.getBytes());
    }
}

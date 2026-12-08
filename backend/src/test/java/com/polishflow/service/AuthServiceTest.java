package com.polishflow.service;

import com.polishflow.dto.AuthResponse;
import com.polishflow.dto.LoginRequest;
import com.polishflow.dto.RegisterRequest;
import com.polishflow.entity.User;
import com.polishflow.exception.DuplicateResourceException;
import com.polishflow.exception.ErrorCode;
import com.polishflow.exception.InvalidCredentialsException;
import com.polishflow.repository.UserRepository;
import com.polishflow.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Plain unit test: the repository and token service are mocks, so no Spring
 * context and no database are started. The real BCrypt encoder is used (with
 * its cheapest setting) so that hashing is actually exercised.
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtService jwtService;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(4);

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository, passwordEncoder, jwtService);
    }

    @Test
    void registerStoresAHashInsteadOfThePassword() {
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtService.generateToken(any(User.class))).thenReturn("token-123");

        AuthResponse response = authService.register(
                new RegisterRequest("eren", "eren@example.com", "correct-horse"));

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(saved.capture());
        String storedHash = saved.getValue().getPasswordHash();

        assertThat(storedHash).isNotEqualTo("correct-horse");
        assertThat(passwordEncoder.matches("correct-horse", storedHash)).isTrue();
        assertThat(response.token()).isEqualTo("token-123");
        assertThat(response.user().username()).isEqualTo("eren");
    }

    @Test
    void registerNormalizesTheEmail() {
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AuthResponse response = authService.register(
                new RegisterRequest("eren", "  Eren@Example.COM ", "correct-horse"));

        verify(userRepository).existsByEmail("eren@example.com");
        assertThat(response.user().email()).isEqualTo("eren@example.com");
    }

    @Test
    void registerRejectsAnEmailThatIsAlreadyUsed() {
        when(userRepository.existsByEmail("eren@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(
                new RegisterRequest("eren", "eren@example.com", "correct-horse")))
                .isInstanceOfSatisfying(DuplicateResourceException.class,
                        ex -> assertThat(ex.getCode()).isEqualTo(ErrorCode.EMAIL_TAKEN));

        verify(userRepository, never()).save(any());
    }

    @Test
    void registerRejectsAUsernameThatIsAlreadyUsed() {
        when(userRepository.existsByUsername("eren")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(
                new RegisterRequest("eren", "eren@example.com", "correct-horse")))
                .isInstanceOfSatisfying(DuplicateResourceException.class,
                        ex -> assertThat(ex.getCode()).isEqualTo(ErrorCode.USERNAME_TAKEN));

        verify(userRepository, never()).save(any());
    }

    @Test
    void loginReturnsATokenForTheCorrectPassword() {
        User user = new User("eren", "eren@example.com", passwordEncoder.encode("correct-horse"));
        when(userRepository.findByEmail("eren@example.com")).thenReturn(Optional.of(user));
        when(jwtService.generateToken(user)).thenReturn("token-123");

        AuthResponse response = authService.login(new LoginRequest("Eren@example.com", "correct-horse"));

        assertThat(response.token()).isEqualTo("token-123");
    }

    @Test
    void loginRejectsAWrongPassword() {
        User user = new User("eren", "eren@example.com", passwordEncoder.encode("correct-horse"));
        when(userRepository.findByEmail("eren@example.com")).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> authService.login(new LoginRequest("eren@example.com", "wrong")))
                .isInstanceOf(InvalidCredentialsException.class);

        verify(jwtService, never()).generateToken(any());
    }

    @Test
    void loginRejectsAnUnknownEmailWithTheSameError() {
        when(userRepository.findByEmail("nobody@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(new LoginRequest("nobody@example.com", "whatever")))
                .isInstanceOf(InvalidCredentialsException.class);
    }
}

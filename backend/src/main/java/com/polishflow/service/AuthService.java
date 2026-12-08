package com.polishflow.service;

import com.polishflow.dto.AuthResponse;
import com.polishflow.dto.LoginRequest;
import com.polishflow.dto.RegisterRequest;
import com.polishflow.dto.UserResponse;
import com.polishflow.entity.User;
import com.polishflow.exception.DuplicateResourceException;
import com.polishflow.exception.ErrorCode;
import com.polishflow.exception.InvalidCredentialsException;
import com.polishflow.repository.UserRepository;
import com.polishflow.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        String username = request.username().trim();

        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException(ErrorCode.EMAIL_TAKEN, "Email is already registered");
        }
        if (userRepository.existsByUsername(username)) {
            throw new DuplicateResourceException(ErrorCode.USERNAME_TAKEN, "Username is already taken");
        }

        // Only the hash is stored; the plain password is never saved or logged.
        User user = new User(username, email, passwordEncoder.encode(request.password()));
        User saved = userRepository.save(user);

        // Registering also logs the user in, so they do not have to type it all again.
        return toAuthResponse(saved);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(normalizeEmail(request.email()))
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }
        return toAuthResponse(user);
    }

    private AuthResponse toAuthResponse(User user) {
        return new AuthResponse(jwtService.generateToken(user), UserResponse.from(user));
    }

    /** "Eren@Mail.com " and "eren@mail.com" must be the same account. */
    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}

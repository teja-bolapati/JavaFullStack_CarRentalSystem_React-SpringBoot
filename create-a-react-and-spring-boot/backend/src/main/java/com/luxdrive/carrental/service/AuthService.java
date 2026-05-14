package com.luxdrive.carrental.service;

import com.luxdrive.carrental.domain.User;
import com.luxdrive.carrental.domain.UserRole;
import com.luxdrive.carrental.domain.UserSession;
import com.luxdrive.carrental.dto.AuthResponse;
import com.luxdrive.carrental.dto.LoginRequest;
import com.luxdrive.carrental.dto.RegisterRequest;
import com.luxdrive.carrental.repository.UserRepository;
import com.luxdrive.carrental.repository.UserSessionRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final UserSessionRepository sessionRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Transactional
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        return createSession(user);
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered");
        }

        User user = userRepository.save(User.builder()
                .fullName(request.fullName().trim())
                .email(email)
                .passwordHash(passwordEncoder.encode(request.password()))
                .phone(request.phone().trim())
                .role(UserRole.CUSTOMER)
                .build());

        return createSession(user);
    }

    @Transactional(readOnly = true)
    public User requireUser(String authorizationHeader) {
        String token = parseBearerToken(authorizationHeader);
        UserSession session = sessionRepository.findByTokenWithUser(token)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Session expired"));

        if (session.isExpired()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Session expired");
        }

        return session.getUser();
    }

    @Transactional(readOnly = true)
    public User requireAdmin(String authorizationHeader) {
        User user = requireUser(authorizationHeader);
        if (user.getRole() != UserRole.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin access required");
        }
        return user;
    }

    private AuthResponse createSession(User user) {
        UserSession session = sessionRepository.save(UserSession.builder()
                .token(UUID.randomUUID().toString())
                .user(user)
                .expiresAt(Instant.now().plus(12, ChronoUnit.HOURS))
                .build());

        return AuthResponse.from(session.getToken(), user);
    }

    private String parseBearerToken(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Login required");
        }
        return authorizationHeader.substring("Bearer ".length()).trim();
    }
}

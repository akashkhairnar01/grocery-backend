package com.localgrocery.service;

import com.localgrocery.model.AuthSession;
import com.localgrocery.repository.AuthSessionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthSessionService {
    private static final int SESSION_DAYS = 7;

    private final AuthSessionRepository authSessionRepository;

    public AuthSessionService(AuthSessionRepository authSessionRepository) {
        this.authSessionRepository = authSessionRepository;
    }

    public String createSession(String role, String name, String email) {
        authSessionRepository.deleteByExpiresAtBefore(LocalDateTime.now());

        AuthSession session = new AuthSession();
        session.setToken(UUID.randomUUID().toString());
        session.setRole(role);
        session.setName(name);
        session.setEmail(email);
        session.setCreatedAt(LocalDateTime.now());
        session.setExpiresAt(LocalDateTime.now().plusDays(SESSION_DAYS));
        authSessionRepository.save(session);
        return session.getToken();
    }

    public SessionPrincipal getSession(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }

        return authSessionRepository.findByToken(token)
                .map(session -> {
                    if (session.getExpiresAt().isBefore(LocalDateTime.now())) {
                        authSessionRepository.delete(session);
                        return null;
                    }

                    return new SessionPrincipal(session.getRole(), session.getName(), session.getEmail());
                })
                .orElse(null);
    }

    public void removeSession(String token) {
        if (token != null && !token.isBlank()) {
            authSessionRepository.deleteByToken(token);
        }
    }

    public record SessionPrincipal(String role, String name, String email) {
    }
}

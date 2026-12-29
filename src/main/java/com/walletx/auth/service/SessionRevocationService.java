package com.walletx.auth.service;

import com.walletx.auth.repository.AuthSessionRepository;
import com.walletx.auth.repository.RefreshTokenRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
public class SessionRevocationService {

    private final AuthSessionRepository sessionRepository;
    private final RefreshTokenRepository refreshTokenRepository;

    public SessionRevocationService(
            AuthSessionRepository sessionRepository,
            RefreshTokenRepository refreshTokenRepository
    ) {
        this.sessionRepository = sessionRepository;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Transactional
    public void revokeCurrentSession(UUID sessionId, UUID userId) {

        var session = sessionRepository.findByIdForUpdate(sessionId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Session not found")
                );

        if (!session.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Invalid session ownership");
        }

        OffsetDateTime now = OffsetDateTime.now();

        if (session.getRevokedAt() == null) {
            session.setRevokedAt(now);
            refreshTokenRepository.revokeAllBySessionId(sessionId, now);
        }
    }

    @Transactional
    public void revokeAllSessions(UUID userId) {

        OffsetDateTime now = OffsetDateTime.now();

        var sessions =
                sessionRepository.findAllByUser_IdAndRevokedAtIsNull(userId);

        for (var session : sessions) {
            session.setRevokedAt(now);
            refreshTokenRepository.revokeAllBySessionId(
                    session.getId(), now
            );
        }
    }
}
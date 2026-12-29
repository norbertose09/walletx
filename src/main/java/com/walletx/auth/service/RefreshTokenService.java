package com.walletx.auth.service;


import com.walletx.auth.entity.AuthSession;
import com.walletx.auth.entity.RefreshToken;
import com.walletx.auth.repository.AuthSessionRepository;
import com.walletx.auth.repository.RefreshTokenRepository;
import com.walletx.user.entity.User;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.Base64;

@Service
public class RefreshTokenService {
    private static final int REFRESH_TOKEN_BYTES = 32;
    private static final long SESSION_LIFETIME_DAYS = 30;

    private final AuthSessionRepository sessionRepository;
    private final RefreshTokenRepository refreshTokenRepository;

    private final SecureRandom secureRandom = new SecureRandom();

    public RefreshTokenService(
            AuthSessionRepository sessionRepository,
            RefreshTokenRepository refreshTokenRepository
    ) {
        this.sessionRepository = sessionRepository;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Transactional
    public IssuedRefreshToken createSession(User user) {
        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime expiresAt = now.plusDays(SESSION_LIFETIME_DAYS);

        AuthSession session = new AuthSession();
        session.setUser(user);
        session.setExpiresAt(expiresAt);

        sessionRepository.save(session);

        return createRefreshToken(session, expiresAt);
    }

    @Transactional(noRollbackFor = RefreshTokenService.RefreshTokenReuseException.class)
    public IssuedRefreshToken rotate (String rawToken) {
        String tokenHash = hashToken(rawToken);

        RefreshToken currentToken = refreshTokenRepository
                .findByTokenHashForUpdate(tokenHash)
                .orElseThrow(InvalidRefreshTokenException::new);

        // Lock the session so only one refresh operation can proceed
        // for this session at a time.
        AuthSession session = sessionRepository
                .findByIdForUpdate(currentToken.getSession().getId())
                .orElseThrow(InvalidRefreshTokenException::new);

        OffsetDateTime now = OffsetDateTime.now();

        // A previously consumed token has been presented again.
        if (currentToken.getUsedAt() != null) {
            revokeSession(session, now);
            throw new RefreshTokenReuseException();
        }

        if (currentToken.getRevokedAt() != null
                || session.getRevokedAt() != null
                || !currentToken.getExpiresAt().isAfter(now)
                || !session.getExpiresAt().isAfter(now)) {
            throw new InvalidRefreshTokenException();
        }

        //Consume the old token
        currentToken.setUsedAt(now);

        //Issue its replacement
        IssuedRefreshToken replacement =
                createRefreshToken(session, session.getExpiresAt());

        session.setLastUsedAt(now);

        return replacement;
    }

    private IssuedRefreshToken createRefreshToken(
            AuthSession session,
            OffsetDateTime expiresAt
    ) {
        byte[] randomBytes = new byte[REFRESH_TOKEN_BYTES];
        secureRandom.nextBytes(randomBytes);

        String rawToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setSession(session);
        refreshToken.setTokenHash(hashToken(rawToken));
        refreshToken.setExpiresAt(expiresAt);

        RefreshToken savedToken =
                refreshTokenRepository.save(refreshToken);

        return new IssuedRefreshToken(rawToken, savedToken);
    }

    private void revokeSession(AuthSession session, OffsetDateTime now) {
        session.setRevokedAt(now);

        // Revoke all refresh tokens belonging to this session.
        // We'll add the repository method in the next step.
        for (RefreshToken token :
                refreshTokenRepository.findAllBySession_Id(session.getId())) {
            token.setRevokedAt(now);
        }
    }

    private String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    rawToken.getBytes(StandardCharsets.UTF_8)
            );

            return java.util.HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 is not available", exception
            );
        }
    }

    public record IssuedRefreshToken(
            String rawToken,
            RefreshToken entity
    ) {}

    public static class InvalidRefreshTokenException
            extends RuntimeException {

        public InvalidRefreshTokenException() {
            super("Invalid or expired refresh token");
        }
    }

    public static class RefreshTokenReuseException
            extends RuntimeException {

        public RefreshTokenReuseException() {
            super("Refresh token reuse detected. Session revoked.");
        }
    }

}

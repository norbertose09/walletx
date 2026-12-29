package com.walletx.auth.service;

import com.walletx.auth.repository.AuthSessionRepository;

import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.UUID;

@Component
public class JwtSessionValidator implements OAuth2TokenValidator<Jwt> {

    private final AuthSessionRepository sessionRepository;

    public JwtSessionValidator(AuthSessionRepository sessionRepository) {
        this.sessionRepository = sessionRepository;
    }

    @Override
    public OAuth2TokenValidatorResult validate(Jwt jwt) {

        String sessionIdClaim = jwt.getClaimAsString("sid");

        if (sessionIdClaim == null) {
            return invalidToken();
        }

        try {
            UUID sessionId = UUID.fromString(sessionIdClaim);

            boolean active = sessionRepository
                    .existsByIdAndRevokedAtIsNullAndExpiresAtAfter(
                            sessionId,
                            OffsetDateTime.now()
                    );

            return active
                    ? OAuth2TokenValidatorResult.success()
                    : invalidToken();

        } catch (IllegalArgumentException exception) {
            return invalidToken();
        }
    }

    private OAuth2TokenValidatorResult invalidToken() {
        return OAuth2TokenValidatorResult.failure(
                new OAuth2Error(
                        "invalid_token",
                        "Session is expired or revoked",
                        null
                )
        );
    }
}
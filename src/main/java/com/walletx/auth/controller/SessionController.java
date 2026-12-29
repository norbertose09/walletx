package com.walletx.auth.controller;

import com.walletx.auth.service.SessionRevocationService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
public class SessionController {

    private final SessionRevocationService revocationService;

    public SessionController(SessionRevocationService revocationService) {
        this.revocationService = revocationService;
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID userId = UUID.fromString(jwt.getSubject());
        UUID sessionId = UUID.fromString(jwt.getClaimAsString("sid"));

        revocationService.revokeCurrentSession(sessionId, userId);

        return ResponseEntity.ok(
                Map.of("message", "Successfully logged out")
        );
    }

    @PostMapping("/logout-all")
    public ResponseEntity<Map<String, String>> logoutAll(
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID userId = UUID.fromString(jwt.getSubject());

        revocationService.revokeAllSessions(userId);

        return ResponseEntity.ok(
                Map.of("message", "All sessions have been revoked")
        );
    }
}
package com.walletx.auth.dto;

import java.util.UUID;

public record TokenResponse (
        String accessToken,
        String refreshToken,
        String tokenType,
        Long expiresIn,
        UUID userId,
        String email
) {
}

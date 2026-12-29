package com.walletx.user.dto.response;

import java.util.UUID;

public record LoginResponse (
        String accessToken,
        String tokenType,
        long expiresIn,
        UUID userId,
        String email
){}

package com.walletx.auth.controller;

import com.walletx.auth.dto.RefreshRequest;
import com.walletx.auth.dto.TokenResponse;
import com.walletx.auth.service.TokenRefreshService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthTokenController {

    private final TokenRefreshService tokenRefreshService;

    public AuthTokenController(TokenRefreshService tokenRefreshService) {
        this.tokenRefreshService = tokenRefreshService;
    }

    @PostMapping("/refresh")
    public TokenResponse refresh(
            @Valid @RequestBody RefreshRequest request
    ) {
        return tokenRefreshService.refresh(request.refreshToken());
    }
}
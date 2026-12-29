package com.walletx.auth.service;

import com.walletx.auth.dto.TokenResponse;
import com.walletx.auth.entity.AuthSession;
import com.walletx.auth.service.RefreshTokenService.IssuedRefreshToken;
import com.walletx.user.entity.User;
import com.walletx.user.repository.UserRepository;

import org.springframework.stereotype.Service;

@Service
public class TokenRefreshService {

    private final RefreshTokenService refreshTokenService;
    private final JwtTokenService jwtTokenService;
    private final UserRepository userRepository;

    public TokenRefreshService(
            RefreshTokenService refreshTokenService,
            JwtTokenService jwtTokenService,
            UserRepository userRepository
    ) {
        this.refreshTokenService = refreshTokenService;
        this.jwtTokenService = jwtTokenService;
        this.userRepository = userRepository;
    }

    public TokenResponse refresh(String rawRefreshToken) {

        IssuedRefreshToken issued =
                refreshTokenService.rotate(rawRefreshToken);

        AuthSession session = issued.entity().getSession();

        User user = userRepository.findById(session.getUser().getId())
                .orElseThrow();

        String accessToken = jwtTokenService.generateAccessToken(
                user,
                session
        );

        return new TokenResponse(
                accessToken,
                issued.rawToken(),
                "Bearer",
                JwtTokenService.ACCESS_TOKEN_LIFETIME_SECONDS,
                user.getId(),
                user.getEmail()
        );
    }
}
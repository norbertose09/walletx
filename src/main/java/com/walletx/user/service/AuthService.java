package com.walletx.user.service;


import com.walletx.auth.dto.TokenResponse;
import com.walletx.auth.service.JwtTokenService;
import com.walletx.auth.service.RefreshTokenService;
import com.walletx.user.dto.request.LoginRequest;
import com.walletx.user.entity.User;
import com.walletx.user.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import java.util.Locale;

@Service
public class AuthService {
    private static final long TOKEN_LIFETIME_SECONDS = 900;

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtTokenService jwtTokenService;
    private final RefreshTokenService refreshTokenService;

    public AuthService( AuthenticationManager authenticationManager,
                        UserRepository userRepository,
                        JwtTokenService jwtTokenService, RefreshTokenService refreshTokenService){
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtTokenService = jwtTokenService;
        this.refreshTokenService = refreshTokenService;
    }

    public TokenResponse login(LoginRequest request) {
        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        //verify the supplied email and password
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        email,
                        request.password()
                )
        );

        //Retrieve the authenticated customers record from the db
        User user = userRepository.findByEmail(email)
                .orElseThrow();

        RefreshTokenService.IssuedRefreshToken issued =
                refreshTokenService.createSession(user);

        String accessToken = jwtTokenService.generateAccessToken(
                user,
                issued.entity().getSession()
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

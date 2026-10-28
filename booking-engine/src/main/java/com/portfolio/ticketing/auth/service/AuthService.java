package com.portfolio.ticketing.auth.service;

import com.portfolio.ticketing.auth.dto.LoginRequest;
import com.portfolio.ticketing.auth.dto.LoginResult;
import com.portfolio.ticketing.auth.entity.RefreshToken;
import com.portfolio.ticketing.auth.exception.InvalidCredentialsException;
import com.portfolio.ticketing.auth.exception.InvalidTokenException;
import com.portfolio.ticketing.auth.exception.UserAccountDeactivatedException;
import com.portfolio.ticketing.auth.repository.RefreshTokenRepository;
import com.portfolio.ticketing.core.security.jwt.JwtService;
import com.portfolio.ticketing.user_management.api.dto.UserCredentialsResponse;
import com.portfolio.ticketing.user_management.api.port.UserFacade;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserFacade facade;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenRepository repository;
    private final long expirationSec;

    public AuthService(UserFacade facade, PasswordEncoder passwordEncoder, JwtService jwtService, RefreshTokenRepository repository, @Value("${app.security.jwt.refresh-expiration-sec}") long refreshExpirationSec) {
        this.facade = facade;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.repository = repository;
        this.expirationSec = refreshExpirationSec;
    }

    public LoginResult login(LoginRequest request) {
        UserCredentialsResponse credentials = facade.findCredentialsByEmail(request.email())
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.password(), credentials.hash())) {
            throw new InvalidCredentialsException();
        }

        if (!credentials.isActive()) {
            throw new UserAccountDeactivatedException("user account is deactivated");
        }

        return issueTokens(credentials);
    }

    public LoginResult refreshToken(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new InvalidTokenException("refresh token was not provided");
        }

        RefreshToken entity = repository.findById(refreshToken)
                .orElseThrow(() -> new InvalidTokenException("refresh token expired or is not valid"));

        UserCredentialsResponse credentials = facade.findCredentialsById(entity.getUserId())
                .orElseThrow(() -> new InvalidTokenException("user for this refresh token not found"));

        if (!credentials.isActive()) {
            repository.deleteById(entity.getToken());
            throw new UserAccountDeactivatedException("user account id deactivated");
        }

        repository.deleteById(entity.getToken());

        return issueTokens(credentials);
    }

    public void logout(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) return;
        repository.deleteById(refreshToken);
    }

    public void logoutAll(String userId) {
        repository.deleteByUserId(userId);
    }

    private LoginResult issueTokens(UserCredentialsResponse credentials) {
        String accessToken = jwtService.generateAccessToken(credentials.id(), credentials.email(), credentials.role());
        String refreshTokenStr = jwtService.generateRefreshToken();

        RefreshToken refreshTokenEntity = new RefreshToken(refreshTokenStr, credentials.id(), expirationSec);
        repository.save(refreshTokenEntity);

        return new LoginResult(accessToken, refreshTokenStr);
    }
}

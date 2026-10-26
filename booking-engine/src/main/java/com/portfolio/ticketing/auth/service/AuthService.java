package com.portfolio.ticketing.auth.service;

import com.portfolio.ticketing.auth.dto.LoginRequest;
import com.portfolio.ticketing.auth.dto.LoginResult;
import com.portfolio.ticketing.auth.entity.RefreshToken;
import com.portfolio.ticketing.auth.exception.RefreshTokenNotFoundException;
import com.portfolio.ticketing.auth.exception.UnauthenticatedException;
import com.portfolio.ticketing.auth.repository.RefreshTokenRepository;
import com.portfolio.ticketing.core.common.exception.UserIsNotActiveException;
import com.portfolio.ticketing.core.common.exception.UserNotFoundException;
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
                .orElseThrow(() -> new UserNotFoundException("user with this email not found"));

        if (!passwordEncoder.matches(request.password(), credentials.hash())) {
            throw new UnauthenticatedException("password is incorrect");
        }

        if (!credentials.isActive()) {
            throw new UserIsNotActiveException("user account is deactivated");
        }

        String accessToken = jwtService.generateAccessToken(credentials.id(), credentials.email(), credentials.role());
        String refreshTokenStr = jwtService.generateRefreshToken();

        RefreshToken refreshToken = new RefreshToken(refreshTokenStr, credentials.id(), expirationSec);
        repository.save(refreshToken);


        return new LoginResult(accessToken, refreshTokenStr);
    }

    public LoginResult refreshToken(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new UnauthenticatedException("refresh token was not provided");
        }

        RefreshToken entity = repository.findById(refreshToken)
                .orElseThrow(() -> new RefreshTokenNotFoundException("refresh token not found"));

        UserCredentialsResponse credentials = facade.findCredentialsById(entity.getUserId())
                .orElseThrow(() -> new UserNotFoundException("user for this refresh token not found"));

        if (!credentials.isActive()) {
            repository.deleteById(entity.getToken());
            throw new UnauthenticatedException("user account id deactivated");
        }

        repository.deleteById(entity.getToken());

        String accessToken = jwtService.generateAccessToken(credentials.id(), credentials.email(), credentials.role());
        String refreshTokenStr = jwtService.generateRefreshToken();

        RefreshToken refreshTokenEntity = new RefreshToken(refreshTokenStr, credentials.id(), expirationSec);
        repository.save(refreshTokenEntity);

        return new LoginResult(accessToken, refreshTokenStr);
    }

    public void logout(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) return;
        repository.deleteById(refreshToken);
    }

    public void logoutAll(String userId) {
        repository.deleteByUserId(userId);
    }
}

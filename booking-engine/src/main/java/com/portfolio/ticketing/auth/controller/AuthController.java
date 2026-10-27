package com.portfolio.ticketing.auth.controller;

import com.portfolio.ticketing.auth.dto.JwtTokenResponse;
import com.portfolio.ticketing.auth.dto.LoginRequest;
import com.portfolio.ticketing.auth.dto.LoginResult;
import com.portfolio.ticketing.auth.service.AuthService;
import com.portfolio.ticketing.core.security.SecurityUserContext;
import com.portfolio.ticketing.core.security.utils.CookieUtils;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService authService;
    private final CookieUtils cookieUtils;

    public AuthController(AuthService authService, CookieUtils cookieUtils) {
        this.authService = authService;
        this.cookieUtils = cookieUtils;
    }

    @PostMapping("/login")
    public ResponseEntity<JwtTokenResponse> login(@RequestBody @Valid LoginRequest request) {
        LoginResult result = authService.login(request);
        ResponseCookie cookie = cookieUtils.createRefreshTokenCookie(result.refreshToken());
        JwtTokenResponse response = new JwtTokenResponse(result.accessToken());

        return ResponseEntity.status(HttpStatus.CREATED).header(HttpHeaders.SET_COOKIE, cookie.toString()).body(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<JwtTokenResponse> refresh(@CookieValue(name = "refresh_token", required = false) String refreshToken) {
        System.out.println(refreshToken);
        LoginResult result = authService.refreshToken(refreshToken);
        ResponseCookie cookie = cookieUtils.createRefreshTokenCookie(result.refreshToken());
        JwtTokenResponse response = new JwtTokenResponse(result.accessToken());

        return ResponseEntity.status(HttpStatus.CREATED).header(HttpHeaders.SET_COOKIE, cookie.toString()).body(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@CookieValue(name = "refresh_token", required = false) String refreshToken) {
        authService.logout(refreshToken);
        ResponseCookie cookie = cookieUtils.cleanRefreshTokenCookie();

        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, cookie.toString()).build();
    }

    @PostMapping("/logout-all")
    public ResponseEntity<Void> logoutAll(@AuthenticationPrincipal SecurityUserContext userContext) {
        authService.logoutAll(userContext.id().toString());
        ResponseCookie cookie = cookieUtils.cleanRefreshTokenCookie();

        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, cookie.toString()).build();
    }
}

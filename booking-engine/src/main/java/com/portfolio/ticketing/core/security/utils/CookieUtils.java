package com.portfolio.ticketing.core.security.utils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class CookieUtils {
    @Value("${app.security.cookie.secure:false}")
    private boolean isSecure;

    @Value("${app.security.cookie.domain:localhost}")
    private String cookieDomain;

    @Value("${app.security.jwt.refresh-expiration-sec:604800}")
    private long refreshTokenExpSec;

    public ResponseCookie createRefreshTokenCookie(String refreshToken) {
        return ResponseCookie.from("refresh_token", refreshToken)
                .httpOnly(true)
                .secure(isSecure)
                .sameSite("strict")
                .domain(cookieDomain)
                .path("/api/auth/refresh")
                .maxAge(refreshTokenExpSec).build();
    }

    public ResponseCookie cleanRefreshTokenCookie() {
        return ResponseCookie.from("refresh_token", "")
                .httpOnly(true)
                .secure(isSecure)
                .sameSite("strict")
                .domain(cookieDomain)
                .path("/api/auth/refresh")
                .maxAge(Duration.ofSeconds(0)).build();
    }
}

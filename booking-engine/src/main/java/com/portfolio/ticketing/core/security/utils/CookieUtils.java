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

    @Value("${app.security.cookie.same-site:Lax}")
    private String sameSite;

    @Value("${app.security.jwt.refresh-expiration-sec:604800}")
    private long refreshTokenExpSec;

    public ResponseCookie createRefreshTokenCookie(String refreshToken) {
        return baseCookieBuilder(refreshToken, Duration.ofSeconds(refreshTokenExpSec)).build();
    }

    public ResponseCookie cleanRefreshTokenCookie() {
        return baseCookieBuilder("", Duration.ZERO).build();
    }

    private ResponseCookie.ResponseCookieBuilder baseCookieBuilder(String value, Duration maxAge) {
        ResponseCookie.ResponseCookieBuilder builder = ResponseCookie.from("refresh_token", value)
                .httpOnly(true)
                .secure(isSecure)
                .sameSite(sameSite)
                .path("/api/v1/auth")
                .maxAge(maxAge);

        if (cookieDomain != null && !cookieDomain.isBlank()) {
            builder.domain(cookieDomain);
        }

        return builder;
    }
}

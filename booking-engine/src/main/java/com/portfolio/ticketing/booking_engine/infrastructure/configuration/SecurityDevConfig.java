package com.portfolio.ticketing.booking_engine.infrastructure.configuration;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtDecoder;

@Configuration
public class SecurityDevConfig {

    @Bean
    @ConditionalOnMissingBean
    public JwtDecoder jwtDecoder() {
        return token -> {
            throw new UnsupportedOperationException("Keycloak is not configured yet. Use MockMvc tests.");
        };
    }
}
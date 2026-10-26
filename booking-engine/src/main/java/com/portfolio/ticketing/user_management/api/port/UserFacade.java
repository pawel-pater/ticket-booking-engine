package com.portfolio.ticketing.user_management.api.port;

import com.portfolio.ticketing.user_management.api.dto.UserCredentialsResponse;

import java.util.Optional;
import java.util.UUID;

public interface UserFacade {
    Optional<UserCredentialsResponse> findCredentialsByEmail(String email);

    Optional<UserCredentialsResponse> findCredentialsById(UUID userId);
}

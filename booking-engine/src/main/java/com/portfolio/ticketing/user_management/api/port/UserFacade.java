package com.portfolio.ticketing.user_management.api.port;

import com.portfolio.ticketing.user_management.api.dto.UserCredentialsResponse;

import java.util.Optional;

public interface UserFacade {
    Optional<UserCredentialsResponse> findCredentialsByEmail(String email);
}

package com.portfolio.ticketing.user_management.api.dto;

import com.portfolio.ticketing.user_management.internal.entity.UserRole;

import java.util.UUID;

public record UserCredentialsResponse(UUID id, String email, String hash, UserRole role, boolean isActive) {

}


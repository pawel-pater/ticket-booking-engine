package com.portfolio.ticketing.user_management.internal.dto;

import com.portfolio.ticketing.user_management.internal.entity.User;

import java.time.Instant;
import java.util.UUID;

public record UserResponse(UUID id, String firstName, String lastName, String email, String role, Instant createdAt,
                           Instant updatedAt) {

    public static UserResponse fromEntity(User user) {
        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getRole().toString(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}

package com.portfolio.ticketing.core.security;

import java.util.UUID;

public record SecurityUserContext(UUID id, String email, String role) {
}

package com.portfolio.ticketing.core.common;

import java.util.UUID;

public record EventCreatedIntegrationEvent(UUID eventId, long capacity) {
}

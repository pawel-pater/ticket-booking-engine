package com.portfolio.ticketing.core.common;

import java.util.UUID;

public record EventCreatedDomainEvent(UUID eventId, long capacity) {
}

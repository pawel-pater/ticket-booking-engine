package com.portfolio.ticketing.core.outbox.infrastructure.application;

public record OutboxEventPublished(String eventType, String payload) {
}

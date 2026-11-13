package com.portfolio.ticketing.core.outbox.infrastructure.application;

public interface OutboxPort {
    void saveMessage(String eventType, String payload);
}

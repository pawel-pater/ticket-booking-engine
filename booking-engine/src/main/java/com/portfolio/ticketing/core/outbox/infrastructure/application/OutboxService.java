package com.portfolio.ticketing.core.outbox.infrastructure.application;

import com.portfolio.ticketing.core.outbox.infrastructure.entity.OutboxMessage;
import com.portfolio.ticketing.core.outbox.infrastructure.repository.OutboxMessageRepository;
import org.springframework.stereotype.Service;

@Service
public class OutboxService implements OutboxPort {
    private final OutboxMessageRepository repository;

    public OutboxService(OutboxMessageRepository repository) {
        this.repository = repository;
    }

    @Override
    public void saveMessage(String eventType, String payload) {
        repository.save(new OutboxMessage(eventType, payload));
    }
}

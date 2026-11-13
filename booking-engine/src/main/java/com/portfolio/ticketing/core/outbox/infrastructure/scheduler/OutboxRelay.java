package com.portfolio.ticketing.core.outbox.infrastructure.scheduler;

import com.portfolio.ticketing.core.outbox.infrastructure.application.OutboxEventPublished;
import com.portfolio.ticketing.core.outbox.infrastructure.entity.OutboxMessage;
import com.portfolio.ticketing.core.outbox.infrastructure.repository.OutboxMessageRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@Slf4j
public class OutboxRelay {
    private final OutboxMessageRepository repository;
    private final ApplicationEventPublisher publisher;

    public OutboxRelay(OutboxMessageRepository repository, ApplicationEventPublisher publisher) {
        this.repository = repository;
        this.publisher = publisher;
    }

    @Scheduled(fixedDelayString = "5000")
    @Transactional
    public void processPendingMessages() {
        List<OutboxMessage> messages = repository.findPendingMessages(50);

        for (OutboxMessage message : messages) {
            try {
                publisher.publishEvent(new OutboxEventPublished(message.getEventType(), message.getPayload()));

                message.markAsProcessed();
            } catch (Exception e) {
                log.error("Failed to process outbox message: " + message.getId(), e);
            }
        }
    }
}
